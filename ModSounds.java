package com.scarymod.herobrine.sound;

import com.scarymod.herobrine.HerobrineMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredHolder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HerobrineMod.MODID);

    // Медленные, глухие шаги — зацикленный звук, проигрывается пока сущность движется рядом с игроком
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_FOOTSTEP = registerSound("herobrine_footstep");

    // Тихий смех вдалеке — проигрывается случайно, когда Херобрин "замечен" но не близко
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_DISTANT_LAUGH = registerSound("herobrine_distant_laugh");

    // Низкий эмбиент-гул, усиливается по мере приближения сущности
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_AMBIENT_DRONE = registerSound("herobrine_ambient_drone");

    // Резкий звук при jumpscare (срабатывает только на близкой дистанции и редко)
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_JUMPSCARE = registerSound("herobrine_jumpscare");

    // Звук телепортации/исчезновения
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_VANISH = registerSound("herobrine_vanish");

    // Если твоя версия Forge ещё использует старый конструктор ResourceLocation(modid, path),
    // замени fromNamespaceAndPath(...) на new ResourceLocation(HerobrineMod.MODID, name).
    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(HerobrineMod.MODID, name)));
    }
}
