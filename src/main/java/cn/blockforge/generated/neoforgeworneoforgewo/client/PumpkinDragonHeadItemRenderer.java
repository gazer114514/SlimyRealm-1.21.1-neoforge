package cn.blockforge.generated.neoforgeworneoforgewo.client;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.items.PumpkinDragonHeadItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 南瓜龙头物品的 GeckoLib 渲染器（物品栏图标、手上、掉落物、戴在头上共用）。
 *
 * GeckoLib 给物品渲染时固定把模型整体搬 (0.5, 0.51, 0.5)，那是按"模型几何中心就在原点
 * 附近"的写法准备的；这份用户提供的龙头模型主体从 y=0 往上长、鼻子还往前伸出 1.2 格，
 * 照搬就会整体往上跑，于是物品栏图标偏到格子上面。这里按模型的真实尺寸重新摆放：
 * 原版渲染管线在摆放前已经减掉 0.5（把模型空间的 (0.5,0.5,0.5) 当作图标框中心），
 * 所以"把几何中心搬到框中心"就是搬 (0.5,0.5,0.5)-几何中心。
 * 因为搬的是模型内部坐标，缩放旋转都在外层，图标不会再因为视角旋转而跑偏。
 *
 * - 物品栏 / 手上 / 掉落物：按整个包围盒的几何中心居中；
 * - 戴在头上：原版玩家渲染器自带的 CustomHeadLayer 负责把头盔槽里的方块搬到头上，
 *   那里"方块中心 = 头部中心"，所以按主体（不算鼻子）中心对齐，鼻子自然往前伸。
 */
public class PumpkinDragonHeadItemRenderer extends GeoItemRenderer<PumpkinDragonHeadItem> {
    /** 模型包围盒中心（单位：格）：x 左右对称、主体加顶角竖向中心约 0.40、含鼻子横向中心约 -0.36 */
    private static final float BOUNDS_CENTER_X = 0.0F;
    private static final float BOUNDS_CENTER_Y = 0.40F;
    private static final float BOUNDS_CENTER_Z = -0.36F;
    /** 主体（不含前伸的鼻子）的竖向/横向中心，戴在头上时按它们对齐（主体 z 从 -7.75 到 8.25 像素） */
    private static final float BODY_CENTER_Y = 0.375F;
    private static final float BODY_CENTER_Z = 0.25F / 16.0F;

    private static PumpkinDragonHeadItemRenderer instance;

    /** 物品栏与手持共用的单例渲染器 */
    public static PumpkinDragonHeadItemRenderer shared() {
        if (instance == null) {
            instance = new PumpkinDragonHeadItemRenderer();
        }
        return instance;
    }

    public PumpkinDragonHeadItemRenderer() {
        super(new SlimeGeoModel<>(
                GeneratedMod.loc("geo/pumpkin_dragon_head.geo.json"),
                GeneratedMod.loc("textures/entity/pumpkin_dragon_slime.png"),
                GeneratedMod.loc("animations/pumpkin_dragon_head.animation.json")));
    }

    @Override
    public void preRender(PoseStack poseStack, PumpkinDragonHeadItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        this.itemRenderTranslations = new Matrix4f(poseStack.last().pose());
        if (isReRender) {
            return;
        }
        if (this.renderPerspective == ItemDisplayContext.HEAD) {
            // 原版头盔层（CustomHeadLayer#translateToHead）把戴在头上的物品统一缩到 0.625 倍，
            // 抵消它需要放大 1/0.625=1.6 倍（那样戴出来和放地上一般大）；龙头本体 16 像素宽、
            // 鼻子还前伸 12 像素，原样戴在头上偏大，所以在抵消之上再整体收到 0.84 倍
            // （1.6 × 0.84 ≈ 1.35），最终戴头尺寸约为方块大小的 84%。
            // 注意顺序：缩放必须写在外面（先进栈）、居中平移写在里面（后入栈）——
            // PoseStack 的变换是"后写的先作用到模型"，若先居中再缩放，
            // 中心点会被倍率二次搬动（(0.5-中心)×倍率），模型就整体偏左约 0.3 格。
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.scale(1.35F, 1.35F, 1.35F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            // 主体横向以 0 为中心，把主体（不含鼻子）的几何中心搬到方块中心 (0.5,0.5,0.5)，
            // 放大围绕方块中心进行，主体仍然正好落在头部中心，鼻子自然往前伸。
            poseStack.translate(0.5F, 0.5F - BODY_CENTER_Y, 0.5F - BODY_CENTER_Z);
        } else {
            poseStack.translate(0.5F - BOUNDS_CENTER_X, 0.5F - BOUNDS_CENTER_Y, 0.5F - BOUNDS_CENTER_Z);
        }
    }
}
