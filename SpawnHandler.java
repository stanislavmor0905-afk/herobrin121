package com.scarymod.herobrine.event;

import com.scarymod.herobrine.HerobrineMod;
import com.scarymod.herobrine.entity.HerobrineEntity;
import com.scarymod.herobrine.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Random;

/**
 * Контролирует, КОГДА и КАК ЧАСТО спавнится Херобрин.
 * Специально сделано редким и условным, чтобы эффект "неожиданности" не терялся от частых появлений.
 * Рекомендуемые условия (настраиваются): ночь, Y < 40 (пещеры), вдали от спавна.
 */
@Mod.EventBusSubscriber(modid = HerobrineMod.MODID)
public class SpawnHandler {

    private static final Random random = new Random();
    // Шанс проверки спавна — раз в ~10 минут игрового времени на одного игрока, и то не гарантированно
    private static final int CHECK_INTERVAL_TICKS = 20 * 60 * 10;
    private static final int SPAWN_CHANCE_DENOMINATOR = 15; // 1 из 15 проверок реально заспавнит сущность

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                if (player.tickCount % CHECK_INTERVAL_TICKS == 0) {
                    tryScarySpawn(level, player);
                }
            }
        }
    }

    private static void tryScarySpawn(ServerLevel level, ServerPlayer player) {
        boolean isNight = level.isNight();
        boolean isDeepEnough = player.getY() < 40;
        boolean farFromSpawn = player.blockPosition().distSqr(level.getSharedSpawnPos()) > 10000; // >100 блоков

        if (!(isNight || isDeepEnough) || !farFromSpawn) {
            return; // условия для "страшного" спавна не выполнены — не пугаем на ровном месте
        }

        if (random.nextInt(SPAWN_CHANCE_DENOMINATOR) != 0) {
            return;
        }

        // Спавн на периферии зрения игрока: 20-40 блоков, в стороне, видимое с угла
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = 20 + random.nextDouble() * 20;
        BlockPos spawnPos = player.blockPosition().offset(
                (int) (Math.cos(angle) * dist), 0, (int) (Math.sin(angle) * dist));

        HerobrineEntity herobrine = ModEntities.HEROBRINE.get().create(level);
        if (herobrine != null) {
            herobrine.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0, 0);
            level.addFreshEntity(herobrine);
        }
    }
}
