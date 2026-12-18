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
    /**
     * 每 tick 转的角度，20 tick 转一圈
     */
    private static final float SPIN_DEGREES_PER_TICK = 18.0F;

    private final FoxModel<?> model;

    public SpinningFoxRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FoxModel<>(context.bakeLayer(ModelLayers.FOX));
        this.shadowRadius = 0.4F;
    }

    /**
     * 与羊 SheepFurLayer 里 jeb_ 名字的彩虹逻辑相同
     */
    private static float[] jebRgb(SpinningFoxEntity entity, float partialTick) {
        int n = DyeColor.values().length;
        int i = entity.tickCount / 25 + entity.getId();
        int k = i % n;
        int l = (i + 1) % n;
        float t = ((entity.tickCount % 25) + partialTick) / 25.0F;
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
        float spin = (entity.tickCount + partialTick) * SPIN_DEGREES_PER_TICK;
        // 和原版生物渲染一样先转 180-yaw 让狐狸朝向飞行方向，再绕 Y 持续旋转
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw + spin));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);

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
