package com.scarymod.herobrine.entity;

import com.scarymod.herobrine.HerobrineMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredHolder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HerobrineMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<HerobrineEntity>> HEROBRINE =
            ENTITY_TYPES.register("herobrine", () -> EntityType.Builder.of(HerobrineEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.95f) // размер как у игрока
                    .clientTrackingRange(64) // виден издалека — важно для "мелькания" на периферии
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(HerobrineMod.MODID, "herobrine").toString()));
}
