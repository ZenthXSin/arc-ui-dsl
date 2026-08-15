package arc.ui.dsl

import arc.func.Floatp
import arc.graphics.Color
import mindustry.ui.Bar

/**
 * Mindustry 特有进度条 [Bar] 的 DSL 构建函数（[TableScope] 扩展）。
 *
 * [Bar] 位于 `mindustry.ui`，仅在有 Mindustry 运行时（mod 内）可用：依据名字+颜色绘制
 * 一格状态条，比例由 [Floatp] 回调提供（如建筑生命/能量/进度）。构造不依赖 [arc.Core.scene]，始终 scene 安全。
 */

/** 追加一条 Mindustry 状态条 [Bar]。@param name 条上文字（可为空）。@param color 条颜色。@param fraction 填充比例回调（0~1，每帧求值，如 `{ building.healthf }`）。 */
fun TableScope.bar(
    name: String,
    color: Color,
    fraction: Floatp,
    init: ElementCellScope<Bar>.() -> Unit = {},
): Bar =
    add({ table.add(Bar(name, color, fraction)).get() }, init)
