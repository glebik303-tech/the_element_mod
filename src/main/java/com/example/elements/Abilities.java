package com.example.elements;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.server.ServerWorld;

import java.util.*;
import java.util.function.IntConsumer;

public class Abilities {
    private static final Map<String, Long> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> NO_FALL = new HashMap<>();
    private static final List<Task> TASKS = new ArrayList<>();
    private static final List<TempBlock> BLOCKS = new ArrayList<>();

    private static class Task {
        ServerPlayerEntity player;
        ServerWorld world;
        int age, duration, interval;
        IntConsumer action;
    }

    private static class TempBlock {
        ServerWorld world;
        BlockPos pos;
        Block block;
        long expires;
    }

    private static String key(ServerPlayerEntity p, Element e, int slot) {
        return p.getUUID() + ":" + e.name() + ":" + slot;
    }

    public static int[] remaining(ServerPlayerEntity p) {
        int[] result = new int[6];
        Element e = PlayerData.element(p);
        if (e == null) return result;
        long now = System.currentTimeMillis();
        for (int i = 0; i < 6; i++) {
            long end = COOLDOWNS.getOrDefault(key(p, e, i), 0L);
            result[i] = (int) Math.max(0, (end - now) / 50);
        }
        return result;
    }

    public static void use(ServerPlayerEntity p, int slot) {
        Element e = PlayerData.element(p);
        if (e == null) {
            Network.message(p, "Сначала выбери стихию (зажми H)");
            return;
        }
        int left = remaining(p)[slot];
        if (left > 0) {
            Network.message(p, "Перезарядка: " + (left / 20 + 1) + " с");
            return;
        }
        COOLDOWNS.put(key(p, e, slot), System.currentTimeMillis() + e.cooldowns[slot] * 1000L);
        if (e == Element.EARTH) earth(p, slot);
        else if (e == Element.WATER) water(p, slot);
        else if (e == Element.AIR) air(p, slot);
        else fire(p, slot);
        Network.message(p, e.abilities[slot]);
        Network.sync(p);
    }

    // ---------- ЗЕМЛЯ ----------
    private static void earth(ServerPlayerEntity p, int slot) {
        IParticleData dust = new BlockParticleData(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
        sound(p, SoundEvents.STONE_BREAK);
        if (slot == 0) {
            for (LivingEntity t : around(p, p.position(), 4)) {
                hit(p, t, 7);
                effect(t, Effects.MOVEMENT_SLOWDOWN, 3, 1);
            }
            particles(p, dust, p.position(), 100, 2);
        } else if (slot == 1) {
            wall(p);
        } else if (slot == 2) {
            effect(p, Effects.DAMAGE_RESISTANCE, 10, 2);
            effect(p, Effects.ABSORPTION, 20, 1);
        } else if (slot == 3) {
            Vector3d look = p.getLookAngle();
            launch(p, look.x * 1.2, 1.0, look.z * 1.2);
            noFall(p, 8);
        } else if (slot == 4) {
            Vector3d c = aim(p, 20);
            for (LivingEntity t : around(p, c, 5)) {
                effect(t, Effects.MOVEMENT_SLOWDOWN, 8, 4);
                effect(t, Effects.WEAKNESS, 8, 1);
            }
            particles(p, dust, c, 200, 3);
        } else {
            task(p, 120, 20, age -> {
                for (LivingEntity t : around(p, p.position(), 10)) {
                    hit(p, t, 6);
                    launch(t, 0, 0.6, 0);
                }
                particles(p, dust, p.position(), 500, 6);
                sound(p, SoundEvents.GENERIC_EXPLODE);
            });
        }
    }

    // ---------- ВОДА ----------
    private static void water(ServerPlayerEntity p, int slot) {
        sound(p, SoundEvents.PLAYER_SPLASH);
        if (slot == 0) {
            for (LivingEntity t : cone(p, 9, 0.9)) hit(p, t, 8);
            Vector3d eye = p.getEyePosition(1.0F);
            for (int i = 1; i <= 18; i++) particles(p, ParticleTypes.SPLASH, eye.add(p.getLookAngle().scale(i * 0.5)), 8, 0.1);
        } else if (slot == 1) {
            p.heal(10);
            effect(p, Effects.REGENERATION, 6, 1);
            p.clearFire();
            particles(p, ParticleTypes.SPLASH, p.position(), 80, 1);
        } else if (slot == 2) {
            for (LivingEntity t : cone(p, 8, 0.5)) {
                hit(p, t, 4);
                push(p.position(), t, 1.8, 0.5);
                t.clearFire();
            }
            particles(p, ParticleTypes.SPLASH, p.position().add(p.getLookAngle().scale(3)), 300, 2);
        } else if (slot == 3) {
            effect(p, Effects.DOLPHINS_GRACE, 15, 1);
            effect(p, Effects.CONDUIT_POWER, 15, 0);
            if (p.isInWater()) {
                Vector3d v = p.getLookAngle().scale(2);
                launch(p, v.x, v.y, v.z);
            }
        } else if (slot == 4) {
            Vector3d c = aim(p, 20);
            for (LivingEntity t : around(p, c, 3)) {
                hit(p, t, 4);
                effect(t, Effects.MOVEMENT_SLOWDOWN, 6, 6);
                effect(t, Effects.DIG_SLOWDOWN, 6, 3);
            }
            particles(p, ParticleTypes.END_ROD, c, 100, 1.5);
        } else {
            Vector3d center = p.position();
            effect(p, Effects.REGENERATION, 10, 2);
            task(p, 60, 5, age -> {
                double r = 2 + age / 5.0;
                for (LivingEntity t : around(p, center, r)) {
                    hit(p, t, 6);
                    push(center, t, 1.2, 0.4);
                }
                ring(p, ParticleTypes.SPLASH, center, r, 10);
                sound(p, SoundEvents.PLAYER_SPLASH);
            });
        }
    }

    // ---------- ВОЗДУХ ----------
    private static void air(ServerPlayerEntity p, int slot) {
        sound(p, SoundEvents.ENDER_DRAGON_FLAP);
        particles(p, ParticleTypes.CLOUD, p.position(), 30, 0.8);
        if (slot == 0) {
            Vector3d v = p.getLookAngle().scale(2.2);
            launch(p, v.x, v.y * 0.5 + 0.2, v.z);
            noFall(p, 5);
        } else if (slot == 1) {
            for (LivingEntity t : cone(p, 8, 0.4)) {
                hit(p, t, 4);
                push(p.position(), t, 2.5, 0.6);
            }
            particles(p, ParticleTypes.CLOUD, p.position().add(p.getLookAngle().scale(3)), 100, 2);
        } else if (slot == 2) {
            launch(p, p.getDeltaMovement().x, 1.5, p.getDeltaMovement().z);
            effect(p, Effects.SLOW_FALLING, 8, 0);
            noFall(p, 10);
        } else if (slot == 3) {
            effect(p, Effects.MOVEMENT_SPEED, 20, 2);
            effect(p, Effects.JUMP, 20, 2);
        } else if (slot == 4) {
            Vector3d c = aim(p, 24);
            for (LivingEntity t : around(p, c, 7)) {
                hit(p, t, 3);
                Vector3d pull = c.subtract(t.position()).scale(0.25);
                launch(t, pull.x, 0.7, pull.z);
            }
            particles(p, ParticleTypes.CLOUD, c, 200, 2);
        } else {
            task(p, 160, 4, age -> {
                Vector3d c = p.position();
                for (LivingEntity t : around(p, c, 8)) {
                    Vector3d d = t.position().subtract(c);
                    launch(t, (-d.z - d.x * 0.3) * 0.15, 0.3, (d.x - d.z * 0.3) * 0.15);
                    if (age % 20 == 0) hit(p, t, 4);
                }
                for (int y = 0; y < 8; y++) {
                    double a = age * 0.3 + y;
                    double r = 1 + y * 0.6;
                    particles(p, ParticleTypes.CLOUD, c.add(Math.cos(a) * r, y, Math.sin(a) * r), 5, 0.2);
                }
            });
        }
    }

    // ---------- ОГОНЬ ----------
    private static void fire(ServerPlayerEntity p, int slot) {
        sound(p, SoundEvents.BLAZE_SHOOT);
        if (slot == 0) {
            Vector3d v = p.getLookAngle();
            SmallFireballEntity ball = new SmallFireballEntity(p.level, p, v.x, v.y, v.z);
            ball.setPos(p.getX() + v.x, p.getEyeY() + v.y, p.getZ() + v.z);
            p.level.addFreshEntity(ball);
        } else if (slot == 1) {
            for (LivingEntity t : around(p, p.position(), 5)) {
                hit(p, t, 5);
                t.setSecondsOnFire(6);
            }
            ring(p, ParticleTypes.FLAME, p.position(), 5, 3);
        } else if (slot == 2) {
            Vector3d v = p.getLookAngle().scale(1.8);
            launch(p, v.x, v.y * 0.5 + 0.3, v.z);
            noFall(p, 5);
            task(p, 15, 1, age -> {
                particles(p, ParticleTypes.FLAME, p.position(), 10, 0.4);
                for (LivingEntity t : around(p, p.position(), 2)) {
                    t.setSecondsOnFire(4);
                    hit(p, t, 5);
                }
            });
        } else if (slot == 3) {
            effect(p, Effects.DAMAGE_BOOST, 15, 1);
            effect(p, Effects.MOVEMENT_SPEED, 15, 0);
            particles(p, ParticleTypes.LAVA, p.position(), 40, 0.8);
        } else if (slot == 4) {
            Vector3d c = aim(p, 30);
            explode(p, c, 3.0F);
        } else {
            Vector3d center = aim(p, 40);
            task(p, 100, 5, age -> {
                Random r = p.getRandom();
                Vector3d c = center.add(r.nextInt(15) - 7, 0, r.nextInt(15) - 7);
                for (int y = 0; y < 12; y++) particles(p, ParticleTypes.FLAME, c.add(0, y, 0), 4, 0.2);
                explode(p, c, 2.5F);
            });
        }
    }

    // ---------- Вспомогательное ----------
    private static List<LivingEntity> around(ServerPlayerEntity p, Vector3d c, double r) {
        return p.level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().move(c.subtract(p.position())).inflate(r),
                t -> t != p && t.isAlive() && !(t instanceof ArmorStandEntity) && !p.isAlliedTo(t)
                        && !(t instanceof TameableEntity && ((TameableEntity) t).isOwnedBy(p)));
    }

    private static List<LivingEntity> cone(ServerPlayerEntity p, double range, double minDot) {
        List<LivingEntity> list = around(p, p.position(), range);
        list.removeIf(t -> {
            Vector3d d = t.getBoundingBox().getCenter().subtract(p.getEyePosition(1.0F));
            return d.length() > range || d.normalize().dot(p.getLookAngle()) < minDot || !p.canSee(t);
        });
        return list;
    }

    private static void hit(ServerPlayerEntity p, LivingEntity t, float damage) {
        t.hurt(DamageSource.playerAttack(p), damage);
    }

    private static void effect(LivingEntity t, Effect effect, int seconds, int amplifier) {
        t.addEffect(new EffectInstance(effect, seconds * 20, amplifier));
    }

    private static void launch(LivingEntity t, double x, double y, double z) {
        t.setDeltaMovement(x, y, z);
        t.hurtMarked = true; // отправить новую скорость клиенту
    }

    private static void push(Vector3d from, LivingEntity t, double force, double up) {
        Vector3d d = t.position().subtract(from).normalize().scale(force);
        launch(t, d.x, up, d.z);
    }

    private static Vector3d aim(ServerPlayerEntity p, double distance) {
        return p.pick(distance, 1.0F, false).getLocation();
    }

    private static void explode(ServerPlayerEntity p, Vector3d c, float power) {
        // Mode.NONE: взрыв не ломает блоки
        p.level.explode(p, c.x, c.y, c.z, power, Explosion.Mode.NONE);
        for (LivingEntity t : around(p, c, power + 1)) t.setSecondsOnFire(5);
    }

    private static void particles(ServerPlayerEntity p, IParticleData type, Vector3d c, int count, double spread) {
        p.getLevel().sendParticles(type, c.x, c.y + 0.5, c.z, count, spread, 0.3, spread, 0.05);
    }

    private static void ring(ServerPlayerEntity p, IParticleData type, Vector3d c, double r, int count) {
        for (int i = 0; i < 32; i++) {
            double a = Math.PI * 2 * i / 32;
            particles(p, type, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), count, 0.2);
        }
    }

    private static void sound(ServerPlayerEntity p, SoundEvent s) {
        p.level.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static void wall(ServerPlayerEntity p) {
        if (!p.mayBuild()) return;
        Direction forward = p.getDirection();
        Direction side = forward.getClockWise();
        BlockPos base = p.blockPosition().relative(forward, 3);
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < 3; y++) {
                BlockPos pos = base.relative(side, x).above(y);
                if (!p.level.getBlockState(pos).isAir()) continue;
                p.level.setBlockAndUpdate(pos, Blocks.COARSE_DIRT.defaultBlockState());
                TempBlock b = new TempBlock();
                b.world = p.getLevel();
                b.pos = pos;
                b.block = Blocks.COARSE_DIRT;
                b.expires = System.currentTimeMillis() + 10000;
                BLOCKS.add(b);
            }
        }
    }

    public static boolean isTemp(Object world, BlockPos pos) {
        for (TempBlock b : BLOCKS) if (b.world == world && b.pos.equals(pos)) return true;
        return false;
    }

    private static void task(ServerPlayerEntity p, int duration, int interval, IntConsumer action) {
        Task t = new Task();
        t.player = p;
        t.world = p.getLevel();
        t.duration = duration;
        t.interval = interval;
        t.action = action;
        TASKS.add(t);
    }

    public static void stopTasks(ServerPlayerEntity p) {
        TASKS.removeIf(t -> t.player.getUUID().equals(p.getUUID()));
    }

    private static void noFall(ServerPlayerEntity p, int seconds) {
        NO_FALL.put(p.getUUID(), System.currentTimeMillis() + seconds * 1000L);
    }

    public static boolean hasNoFall(ServerPlayerEntity p) {
        return NO_FALL.getOrDefault(p.getUUID(), 0L) > System.currentTimeMillis();
    }

    public static void tick() {
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            Task t = it.next();
            if (!t.player.isAlive() || t.player.level != t.world || t.age >= t.duration) {
                it.remove();
                continue;
            }
            if (t.age % t.interval == 0) t.action.accept(t.age);
            t.age++;
        }
        long now = System.currentTimeMillis();
        for (Iterator<TempBlock> it = BLOCKS.iterator(); it.hasNext(); ) {
            TempBlock b = it.next();
            if (b.expires <= now) {
                restore(b);
                it.remove();
            }
        }
    }

    private static void restore(TempBlock b) {
        if (b.world.getBlockState(b.pos).getBlock() == b.block) b.world.removeBlock(b.pos, false);
    }

    public static void shutdown() {
        BLOCKS.forEach(Abilities::restore);
        BLOCKS.clear();
        TASKS.clear();
        COOLDOWNS.clear();
        NO_FALL.clear();
    }
}
