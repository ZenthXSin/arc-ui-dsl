# IE Arc UI DSL 库

`arc.ui.dsl` 提供对 **Arc 引擎（v159.7）** UI 控件的组合式 Kotlin DSL，用于在 Mod 中声明式构建界面，替代原版 `table { t -> ... }` 的 lambda-参数式写法。

包内 Kotlin 文件与作用域见下方 API 总览。所有元素构建函数都是 [TableScope] 的扩展。

---

## 一、设计理念

### 组合式 receiver DSL

传统的 Mindustry/arc 写法是「传参式」嵌套：

```kotlin
root.table { t2 ->
    t2.add(label("标题"))
    t2.row()
}
```

本 DSL 改为 **receiver 式**：块内 `this` 同时是「元素作用域」与「cell 作用域」——

```kotlin
root.scoped {
    label("标题") { pad(5f) }      // 元素+cell 都在块内配
    row()
    table {
        // this 是子 TableScope
        repeat(3) { label("项"); row() }
    }.growX()                      // 对子容器的 cell 配置
}
```

- **元素作用域**：写元素属性（`touchable = ...`）、绑事件（`clicked { }`、`update { }`）、加子元素（`label {}`、`table {}`）。
- **cell 作用域**：直接调 `pad/fillX/grow/width/top/align/colspan` 等，作用于「本 scope 元素在父容器中的 cell」。

### 统一 cell 配置

`pad/fillX/grow/size/...` 等方法由接口 [CellConfig] 统一提供，`TableScope`、`ElementCellScope`、`PaneScope`、`DialogScope`、`TreeScope` 都实现它，因此这些方法在任何 scope 内写法完全一致。

> **顶层 root 的 cell 为 null**：`Table.scoped {}` 的顶层块内调用 cell 方法**不生效也不崩溃**。若要在 root 上配置自身尺寸，直接用 `self`/`table` 或底层 `Table` API。

---

## 二、快速上手

```kotlin
import arc.ui.dsl.*   // 引入 DSL
import arc.graphics.g2d.*   // 按需

// 某个界面的根容器（例如从既有 Table 开始）
fun build(root: Table) {
    root.scoped {
        background = Tex.pane
        align(Align.top)

        table {
            label("设置") { setFontScale(1.5f) }   // receiver 是 Label，可调其公开方法
            row()
            textButton("开始") {                   // 文本按钮是 textButton
                clicked { Log.info("clicked") }
                size(120f, 40f)
            }
            row()
            progressBar(0f, 100f, 1f) { growX() }
            row()
            checkBox("启用") { padTop(4f) }
        }.pad(10f)
    }
}
```

---

## 三、API 总览

### 顶层入口（Scoped.kt）

| API | 说明 |
| --- | --- |
| `Table.scoped { }` | 对既有 root Table 开 DSL，返回 `TableScope` |
| `TableScope.repeat(n) { }` | 重复执行 n 次子 DSL，用于批量生成行/列 |

### 容器与核心（TableScope.kt）

| API | 说明 |
| --- | --- |
| `table { }` / `table(bg) { }` | 子容器；返回 `TableScope`，其 cell 用 `.pad(...)` 等方法配置 |
| `add(element) { }` / `add { elem } { }` | 追加任意元素；前者写现成实例，后者懒构造 |
| `label(text) { }` | 文本标签 |
| `image(tex/drawable) { }` | 图片（纹理 / Drawable） |
| `self` / `table` | 取得底层 `Table`（转给外部 builder） |
| `background` / `touchable` / `name` / `color` / `clicked()` / `update()` / `align()`/`row()` / `clear()` / `reset()` | 元素属性与行布局 |

### 按钮（Buttons.kt）

| API | 说明 |
| --- | --- |
| `button { }` | 普通 `Button` |
| `textButton(text) { }` | 文本 `TextButton` |
| `imageButton(drawable/region) { }` | 图标 `ImageButton` |
| `checkBox(text) { }` | 复选 `CheckBox` |

### 输入（Inputs.kt）

| API | 说明 |
| --- | --- |
| `slider(min,max,step[vertical,style]) { }` | 滑块 |
| `progressBar(min,max,step[vertical,style]) { }` | 进度条（**注意需 scene 或显式 style**，见下） |
| `textField([text,style]) { }` | 单行输入 |
| `textArea([text,style]) { }` | 多行输入 |
| `touchpad(deadzone[style]) { }` | 摇杆 |
| `E.tooltip { }` | 任意元素加提示（内容用 `TableScope` DSL） |

### 容器（Containers.kt）

| API | 说明 |
| --- | --- |
| `pane { content { ... } }` / `pane(style) { }` | 滚动面板（`PaneScope`，内容在 `content` 或 `content { }` 中） |
| `stackContent { } { }` / `stack(vararg) { }` | 堆叠容器 |
| `spacerX(w)` / `spacerY(h)` / `spacer(w,h)` | 占位空白 |
| `collapser(content){collapsed} { }` / `collapser(collapsed) { }` | 可折叠容器 |

### 窗口/对话框（window/）

| API | 说明 |
| --- | --- |
| `dialog(title) { ... }.show()` / `dialogShow(title) { }` | arc 对话框（`DialogScope`，内容 `/ cont {}`，按钮区 `/ buttons {}`） |
| `baseDialog(title) { ... }.show()` / `baseDialogShow(title) { }` | Mindustry 默认对话框（`BaseDialogScope`，带关闭按钮/背景/标题图，mod 首选） |

### 杂项（misc/）

| API | 说明 |
| --- | --- |
| `colorImage(color) { }` | 纯色块（scene 安全） |
| `E.group(ButtonGroup)` / `E.singleGroup()` | 按钮单选互斥 |
| `tree { node { ... } }` / `node { }` | 树（`TreeScope`，节点用 `TableScope` 布局行） |

### Mindustry 特有控件（mindustry/，仅 mod 内可用）

| API | 说明 |
| --- | --- |
| `borderImage(region[,thick]) { }` | 带描边边框的图像（`BorderImage`） |
| `reqImage(element/region, valid) { }` | 条件满足才显示、否则叠红色删除线（`ReqImage`） |
| `gridImage(w, h) { }` | 网格线背景（`GridImage`，编辑器/选区背景） |
| `bar(name, color, fraction) { }` | Mindustry 状态条（`Bar`，生命/能量/进度条） |

### 统一 cell 配置（CellConfig.kt）

`pad/padX/padY/padLeft/padRight/padTop/padBottom`、`fill/fillX/fillY`、`grow/growX/growY/expand`、`width/height/size/minWidth/minHeight/maxWidth/maxHeight`、`align/top/bottom/left/right/center`、`colspan`、`uniform`。

---

## 四、元素作用域实例

`ElementCellScope<T>`（见 ElementCellScope.kt）用于「建元素的同时配元素属性与 cell」：

```kotlin
val btn = textButton("开始") {   // 返回 TextButton 本体
    touchable = Touchable.enabled
    clicked { doThing() }
    pad(5f)                     // cell
    size(120f, 40f)             // cell
}
```

---

## 五、scene 安全（重要）

Arc 中很多控件提供了「无 style 便捷构造」，它们内部调用 `Element.getScene().getStyle(Style)`；而 `getScene()`（`stage`）在元素**尚未加入已挂载的 Scene 时返回 null**，会导致 NPE。

本库的处理策略：

| 情况 | 策略 |
| --- | --- |
| 按钮 / CheckBox / TextField / TextArea / Touchpad / Slider（无 style） | 因使用 `table.add(新控件())` 惰性构造，加入时元素已处于场景树，**scene 安全** |
| `progressBar` / `pane` / `dialog` / `tree` / `baseDialog` | 这些控件只提供带 style 构造，库内显式 `Core.scene.getStyle(...)`，**需在构建界面时（Core.scene 已运行）调用**；否则请传显式 style |
| `colorImage` / `borderImage` / `reqImage` / `gridImage` / `bar` | 构造完全不取 style，始终安全 |

> 详细证据：`source/Arc/arc-core/src/arc/scene/ui/Button.java`（`Button()` → `scene.getStyle(ButtonStyle)`）、`Element.java`（`getScene()` 返回 `stage`）。

---

## 六、与底层 API 的关系

- 每个 scope 都持有底层控件（`TableScope.table`、`PaneScope.pane`、`DialogScope.dialog`、`TreeScope.tree`、`ElementCellScope.elem`），可在 DSL 之外继续操作底层 API。
- DSL 只是**声明式壳**，不改变控件行为；返回控件的函数（如 `textButton()`）可直接拿返回值做后续处理。

---

## 七、文件结构

```
ie/core/ui/
├── README.md            本文档
├── Scoped.kt            顶层入口 Table.scoped{} / repeat
├── core/                核心作用域
│   ├── TableScope.kt        核心作用域、table/label/image/add、元素与行布局
│   ├── ElementCellScope.kt  任意元素的 cell 作用域（elem + cell）
│   └── CellConfig.kt        统一 cell 配置接口（pad/fill/grow/…）
├── widget/              基础控件构建
│   ├── Buttons.kt           button / textButton / imageButton / checkBox
│   └── Inputs.kt            slider / progressBar / textField / textArea / touchpad / tooltip
├── container/           容器类控件
│   └── Containers.kt        PaneScope / stack / spacer / collapser
├── window/              窗口/对话框
│   ├── Dialog.kt            DialogScope / dialog / dialogShow
│   └── BaseDialog.kt        BaseDialogScope / baseDialog / baseDialogShow（Mindustry 默认对话框）
├── mindustry/           Mindustry 特有控件（仅 mod 内可用）
│   ├── Images.kt            borderImage / reqImage / gridImage
│   └── Bar.kt               bar 状态条
└── misc/                杂项
    └── Misc.kt              colorImage / ButtonGroup 互斥 / TreeScope
```
