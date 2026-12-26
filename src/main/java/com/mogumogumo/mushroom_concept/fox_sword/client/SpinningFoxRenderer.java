package com.mogumogumo.mushroom_concept.fox_sword.client;

import com.mogumogumo.mushroom_concept.fox_sword.entity.SpinningFoxEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpinningFoxRenderer extends EntityRenderer<SpinningFoxEntity> {
    private static final ResourceLocation FOX_TEXTURE = new ResourceLocation("textures/entity/fox/fox.png");
    /** 大狐狸的模型放大倍数。 */
    private static final float BIG_FOX_SCALE = 2.6F;
    /**
     * 每 20 tick = 1 秒，渐变过渡到下一种颜色。
     */
    private static final int COLOR_SEGMENT_TICKS = 20;
    /**
     * 黄金比例共轭：用实体 ID 乘以它取小数部分，把相邻实体的颜色相位尽量均匀错开。
     */
    private static final double COLOR_PHASE_STEP = 0.6180339887498949;

    private final FoxModel<?> model;

    public SpinningFoxRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FoxModel<>(context.bakeLayer(ModelLayers.FOX));
        this.shadowRadius = 0.4F;
    }

    /**
     * 在羊 jeb_ 彩虹渐变的基础上，给每个实体加不同的颜色相位：
     * 每一只狐狸的颜色都不一样，并各自每 1 秒平滑过渡到自己的下一种颜色。
     */
    private static float[] jebRgb(SpinningFoxEntity entity, float partialTick) {
        int n = DyeColor.values().length;
        double rawPhase = entity.getId() * COLOR_PHASE_STEP;
        float entityOffset = (float) (rawPhase - Math.floor(rawPhase));
        float position = (entity.tickCount + partialTick) / (float) COLOR_SEGMENT_TICKS + entityOffset * n;
        int base = (int) Math.floor(position);
        int k = Math.floorMod(base, n);
        int l = (k + 1) % n;
        float t = position - base;
        float[] a = Sheep.getColorArray(DyeColor.byId(k));
        float[] b = Sheep.getColorArray(DyeColor.byId(l));
        return new float[]{
                a[0] * (1.0F - t) + b[0] * t,
                a[1] * (1.0F - t) + b[1] * t,
                a[2] * (1.0F - t) + b[2] * t
        };
    }

    @Override
    public void render(SpinningFoxEntity entity, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int packedLight) {
        pose.pushPose();

        float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        boolean bigFox = entity.isBigFox();
        // 每个实体独立的时变旋转：角速度不断变化，并会自然换向。
        // 小狐狸进入目标 3 格内后进入锁定状态，旋转立即归零，模型正对直线撞击方向；
        // 大狐狸永远不锁定，无论飞行还是停在原地都只持续旋转。
        float spin = entity.isRotationLocked() ? 0.0F : entity.getSpinDegrees(partialTick);
        float scale = bigFox ? BIG_FOX_SCALE : 1.0F;
        // EntityModel 的 young 默认是 true。原版渲染器每帧按生物年龄设置，这里自定义渲染也要显式设置：
        // 大狐狸使用成年狐狸模型（young = false），小狐狸保持幼狐形态（young = true）。
        this.model.young = !bigFox;
        // 和原版生物渲染一样先转 180-yaw 让狐狸朝向飞行方向，再绕 Y 持续旋转
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw + spin));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.scale(scale, scale, scale);
        pose.translate(0.0F, -1.501F, 0.0F);
        this.shadowRadius = bigFox ? 0.9F : 0.4F;

        float[] rgb = jebRgb(entity, partialTick);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(FOX_TEXTURE));
        this.model.renderToBuffer(pose, consumer, packedLight, OverlayTexture.NO_OVERLAY, rgb[0], rgb[1], rgb[2], 1.0F);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SpinningFoxEntity entity) {
        return FOX_TEXTURE;
    }
}
