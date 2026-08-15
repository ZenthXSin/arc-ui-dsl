package arc.ui.dsl

import arc.func.Boolp
import arc.graphics.g2d.TextureRegion
import arc.scene.Element
import mindustry.ui.BorderImage
import mindustry.ui.GridImage
import mindustry.ui.ReqImage

/**
 * Mindustry 特有图像类控件的 DSL 构建函数（[TableScope] 扩展）。
 *
 * 这些控件位于 `mindustry.ui`（而非 arc 的 [arc.scene.ui]），仅在有 Mindustry 运行时（mod 内）可用：
 * [BorderImage]（带边框图）、[ReqImage]（条件满足才显示/叠打叉）、[GridImage]（网格线背景）。
 *
 * 三者构造均不依赖 [arc.Core.scene]，始终 scene 安全。
 */

/** 追加带边框的 [BorderImage]（图像 + 描边边框）。@param thickness 边框厚度（像素）。边框色默认 Pal.gray，可在 init 里改 [BorderImage.borderColor]。 */
fun TableScope.borderImage(
    region: TextureRegion?,
    thickness: Float = 4f,
    init: ElementCellScope<BorderImage>.() -> Unit = {},
): BorderImage =
    add({ table.add(BorderImage(region, thickness)).get() }, init)

/** 追加 [ReqImage]：条件有效时不打叉显示原元素；无效时叠加红色删除线。@param element 底层元素。@param valid 有效性判定。 */
fun TableScope.reqImage(element: Element, valid: Boolp, init: ElementCellScope<ReqImage>.() -> Unit = {}): ReqImage =
    add({ table.add(ReqImage(element, valid)).get() }, init)

/** 追加按区域纹理构造的 [ReqImage]。@param region 底层图像。@param valid 有效性判定。 */
fun TableScope.reqImage(region: TextureRegion?, valid: Boolp, init: ElementCellScope<ReqImage>.() -> Unit = {}): ReqImage =
    add({ table.add(ReqImage(region, valid)).get() }, init)

/** 追加 [GridImage]：绘制 w×h 网格线的纯 Element（用作编辑器/选区背景）。@param w 横向网格数。@param h 纵向网格数。 */
fun TableScope.gridImage(w: Int, h: Int, init: ElementCellScope<GridImage>.() -> Unit = {}): GridImage =
    add({ table.add(GridImage(w, h)).get() }, init)
