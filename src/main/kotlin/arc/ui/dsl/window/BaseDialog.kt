package arc.ui.dsl

import arc.Core
import arc.graphics.Color
import arc.scene.Scene
import arc.scene.ui.Dialog
import arc.scene.ui.layout.Cell
import mindustry.ui.dialogs.BaseDialog

/**
 * BaseDialog 作用域 —— 集 [mindustry.ui.dialogs.BaseDialog] 本体、内容区 [cont]、按钮区 [buttons]
 * 与 cell 配置于一体。
 *
 * [BaseDialog] 是 Mindustry mod 最常用的对话框（相较 arc [Dialog] 增加默认背景、标题图、
 * 关闭按钮等），内容写在 [cont]（等价 `cont { ... }`），底部按钮写在 [buttons]（等价 `buttons { ... }`）。
 * 创建时 cell 为 null，多数情况下直接 [show] 到 [Core.scene]。
 *
 * 用法：
 * ```kotlin
 * baseDialog("设置") {
 *     cont { label("……"); row(); textButton("确定") { clicked { it.hide() } } }
 *     addCloseButton()
 * }.show()
 * ```
 *
 * @author Eve
 */
open class BaseDialogScope @JvmOverloads constructor(
    /** 本 scope 承载的 [BaseDialog]。 */
    val dialog: BaseDialog,
    cell: Cell<*>? = null
) : CellConfig {

    /** 本 scope 元素在父容器中的 cell；Dialog 通常独立为 null。 */
    override var cell: Cell<*>? = cell
        internal set

    /** 内容区 [TableScope]（Dialog 中部）。 */
    val cont: TableScope = TableScope(dialog.cont, null)

    /** 底部按钮区 [TableScope]。 */
    val buttons: TableScope = TableScope(dialog.buttons, null)

    // ---- 标题 ----

    /** 对话框标题文本。 */
    var title: String
        get() = dialog.title.text.toString()
        set(v) { dialog.title.setText(v) }

    /** 设置标题文本颜色。 */
    fun setTitleColor(color: Color) = dialog.setTitleColor(color)

    // ---- BaseDialog 行为 ----

    /** 右上角加关闭按钮（[BaseDialog.addCloseButton]）。 */
    fun addCloseButton() = dialog.addCloseButton()
    /** 显示时回调。 */
    fun shown(r: Runnable) = dialog.shown(r)
    /** 隐藏时回调。 */
    fun hidden(r: Runnable) = dialog.hidden(r)
    /** 关闭时回调。 */
    fun closeOnBack() = dialog.closeOnBack()
    /** 是否模态（模态时阻断外部点击，必须关闭才能继续）。 */
    fun isModal(): Boolean = dialog.isModal()
    /** 设置是否模态（阻断外部点击）。 */
    fun setModal(m: Boolean) = dialog.setModal(m)
    /** 设置是否可拖动。 */
    fun setMovable(m: Boolean) = dialog.setMovable(m)

    /** 显示（默认到 [Core.scene]）。 */
    fun show(stage: Scene = Core.scene): Dialog = dialog.show(stage)
    /** 隐藏。 */
    fun hide() = dialog.hide()
    /** 切换显示/隐藏。 */
    fun toggle() = dialog.toggle()

    // ---- 内容/按钮区便捷 ----

    /** 在内容区 [TableScope] 上运行 DSL。 */
    fun cont(init: TableScope.() -> Unit): TableScope = cont.apply(init)
    /** 在按钮区 [TableScope] 上运行 DSL。 */
    fun buttons(init: TableScope.() -> Unit): TableScope = buttons.apply(init)
}

/**
 * 创建并返回 [BaseDialog]（Mindustry 默认样式，独立顶层窗口，不加入宿主 cell）。
 * 因 [BaseDialog] 构造需要非空 [Dialog.DialogStyle]，这里经 [Core.scene.getStyle] 取默认样式
 * （需 scene 已在运行，即构建界面时）。
 */
fun TableScope.baseDialog(title: String, init: BaseDialogScope.() -> Unit = {}): BaseDialog {
    val d = BaseDialog(title)
    BaseDialogScope(d).init()
    return d
}

/** 创建并返回一个已接入 [Core.scene] 并已 [Dialog.show] 的 [BaseDialog]。 */
fun TableScope.baseDialogShow(title: String, init: BaseDialogScope.() -> Unit = {}): BaseDialog {
    val d = baseDialog(title, init)
    d.show()
    return d
}
