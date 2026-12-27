package com.scarymod.herobrine.entity;

import com.scarymod.herobrine.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.List;
import java.util.Random;

/**
 * Херобрин: редко появляющаяся сущность-"призрак".
 * Логика:
 *  - Основное время невидим / не заспавнен — спавнится точечно (см. SpawnHandler, не включён в этот файл).
 *  - На дальней дистанции (20-45 блоков) может "мелькнуть" в поле зрения игрока и исчезнуть (саспенс).
 *  - На близкой дистанции (менее 8 блоков), ночью/в пещере, с низким шансом за тик — триггерит jumpscare:
 *    резкий звук + телепорт прямо перед игроком на долю секунды + исчезновение.
 *  - Не наносит урона напрямую — сущность пугает, а не убивает (баланс "атмосферный хоррор", не "мод на смерть").
 */
public class HerobrineEntity extends Monster {

    private final Random random = new Random();

    private int ticksSinceLastSeen = 0;
    private int jumpscareCooldown = 0; // не даёт пугать слишком часто одного и того же игрока
    private static final int JUMPSCARE_COOLDOWN_TICKS = 20 * 60 * 5; // 5 минут между скримерами на одного игрока

    public HerobrineEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoAi(false);
        this.setPersistenceRequired(); // не деспавнится случайно, но спавнится редко и контролируемо извне
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D) // не передвигается обычным образом — перемещается телепортами
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D); // без урона — только испуг
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            return;
        }

        if (jumpscareCooldown > 0) {
            jumpscareCooldown--;
        }

        List<Player> nearbyPlayers = this.level().getEntitiesOfClass(Player.class,
                this.getBoundingBox().inflate(48, 16, 48));

        if (nearbyPlayers.isEmpty()) {
            // Никого рядом — исчезаем сразу, не задерживаемся в мире
            this.discard();
            return;
        }

        Player target = nearbyPlayers.get(0);
        double distance = this.distanceTo(target);

        boolean isDark = this.level().getMaxLocalRawBrightness(this.blockPosition()) <= 4;

        if (distance <= 8.0D && isDark && jumpscareCooldown <= 0 && random.nextInt(600) == 0) {
            triggerJumpscare(target);
            return;
        }

        if (distance > 20.0D && distance < 45.0D && random.nextInt(100) == 0) {
            playDistantAmbient();
        }

        // Глухие шаги, пока сущность "активна" рядом с игроком (не близко, атмосферно)
        if (distance < 32.0D && this.tickCount % 13 == 0) {
            this.level().playSound(null, this.blockPosition(),
                    ModSounds.HEROBRINE_FOOTSTEP.get(), SoundSource.HOSTILE,
                    1.0F, 0.7F + random.nextFloat() * 0.3F);
        }

        ticksSinceLastSeen++;
        // Сущность не задерживается долго в мире — исчезает через ~30 секунд, если ничего не произошло
        if (ticksSinceLastSeen > 20 * 30) {
            vanish();
        }
    }

    private void triggerJumpscare(Player target) {
        jumpscareCooldown = JUMPSCARE_COOLDOWN_TICKS;

        // Телепорт прямо перед игроком, на расстоянии вытянутой руки
        double angle = Math.toRadians(target.getYRot());
        double dx = -Math.sin(angle) * 1.5;
        double dz = Math.cos(angle) * 1.5;
        this.teleportTo(target.getX() + dx, target.getY(), target.getZ() + dz);
        this.lookAt(target, 180F, 180F);

        this.level().playSound(null, this.blockPosition(),
                ModSounds.HEROBRINE_JUMPSCARE.get(), SoundSource.HOSTILE, 1.5F, 1.0F);

        // Исчезает почти сразу после появления — классический "скример и пропал"
        this.discard();
    }

    private void playDistantAmbient() {
        if (random.nextBoolean()) {
            this.level().playSound(null, this.blockPosition(),
                    ModSounds.HEROBRINE_DISTANT_LAUGH.get(), SoundSource.AMBIENT,
                    0.6F, 0.8F + random.nextFloat() * 0.4F);
        } else {
            this.level().playSound(null, this.blockPosition(),
                    ModSounds.HEROBRINE_AMBIENT_DRONE.get(), SoundSource.AMBIENT,
                    0.5F, 1.0F);
        }
    }

    private void vanish() {
        this.level().playSound(null, this.blockPosition(),
                ModSounds.HEROBRINE_VANISH.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        this.discard();
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false; // не горит днём — просто не любит появляться при дневном свете (логика в SpawnHandler)
    }

    @Override
    public float getPathfindingMalus(PathType type) {
        return 0; // не боится огня/опасностей — он не ходит обычным образом вовсе
    }
}
