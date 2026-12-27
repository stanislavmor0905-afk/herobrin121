package com.scarymod.herobrine.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scarymod.herobrine.HerobrineMod;
import com.scarymod.herobrine.entity.HerobrineEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Рендерит Херобрина, используя стандартную гуманоидную модель (как у обычного Steve-скина).
 * Текстура herobrine.png рисуется вручную (не основана на фото реального человека) —
 * см. README: обычный скин Steve + белые/пустые глаза.
 */
public class HerobrineRenderer extends HumanoidMobRenderer<HerobrineEntity, HumanoidModel<HerobrineEntity>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HerobrineMod.MODID, "textures/entity/herobrine.png");

    public HerobrineRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(HerobrineEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(HerobrineEntity entity, PoseStack poseStack, float partialTickTime) {
        // Рендерится в полный рост игрока, без искажений масштаба
        poseStack.scale(1.0F, 1.0F, 1.0F);
    }
}
