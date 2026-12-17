package com.skystrike;

import net.minecraft.block.BlockState;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Visual part of the blast: debris burst, expanding dust ring, rising smoke column
 * with a mushroom cap. Particles are spread over several ticks to stay light on the server/client.
 */
public final class ExplosionFx {
    private static final List<Task> TASKS = new ArrayList<>();

    private static final class Task {
        final ServerWorld world;
        final Vec3d pos;
        final BlockStateParticleEffect dust;
        final float scale;
        final int maxAge;
        int age = 0;

        Task(ServerWorld world, Vec3d pos, BlockState ground, float power) {
            this.world = world;
            this.pos = pos;
            this.dust = new BlockStateParticleEffect(ParticleTypes.BLOCK, ground);
            this.scale = MathHelper.clamp(power / 6.0f, 0.5f, 4.0f);
            this.maxAge = SkyStrikeConfig.INSTANCE.smokeTicks;
        }
    }

    public static void start(ServerWorld world, Vec3d pos, BlockState ground, float power) {
        if (!SkyStrikeConfig.INSTANCE.enabled) return;
        Task t = new Task(world, pos, ground, power);
        Random r = world.getRandom();

        // flash + initial burst
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.5, pos.z, 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.5, pos.z, 60, 1.5 * t.scale, 0.8 * t.scale, 1.5 * t.scale, 0.15);
        world.spawnParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.5, pos.z, 25, 1.0, 0.5, 1.0, 0.0);

        // debris: count = 0 -> (dx, dy, dz) * speed is used as the particle velocity
        int debris = (int) (70 * t.scale);
        for (int i = 0; i < debris; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double horiz = (0.2 + r.nextDouble() * 0.9) * t.scale;
            double up = (0.4 + r.nextDouble() * 1.1) * t.scale;
            world.spawnParticles(t.dust, pos.x, pos.y + 0.3, pos.z, 0,
                    Math.cos(a) * horiz, up, Math.sin(a) * horiz, 1.0);
        }

        world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.BLOCKS, 8.0f, 0.6f);
        world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE,
                SoundCategory.BLOCKS, 6.0f, 0.5f);

        TASKS.add(t);
    }

    public static void tick(ServerWorld world) {
        if (TASKS.isEmpty()) return;
        if (!SkyStrikeConfig.INSTANCE.enabled) { // switched off: stop smoke/dust that is still running
            TASKS.clear();
            return;
        }
        Iterator<Task> it = TASKS.iterator();
        while (it.hasNext()) {
            Task t = it.next();
            if (t.world != world) continue;
            if (t.age >= t.maxAge) {
                it.remove();
                continue;
            }
            step(t);
            t.age++;
        }
    }

    private static void step(Task t) {
        ServerWorld w = t.world;
        Random r = w.getRandom();
        Vec3d p = t.pos;
        int age = t.age;
        float s = t.scale;

        // 1) shock/dust ring on the ground, first ~12 ticks
        if (age <= 12) {
            double radius = age * 1.3 * s;
            int points = 20;
            for (int i = 0; i < points; i++) {
                double a = (Math.PI * 2 / points) * i + r.nextDouble() * 0.2;
                double x = p.x + Math.cos(a) * radius;
                double z = p.z + Math.sin(a) * radius;
                w.spawnParticles(ParticleTypes.CLOUD, x, p.y + 0.3, z, 0,
                        Math.cos(a) * 0.35, 0.05, Math.sin(a) * 0.35, 1.0);
                if (i % 2 == 0) {
                    w.spawnParticles(t.dust, x, p.y + 0.3, z, 0,
                            Math.cos(a) * 0.3, 0.25, Math.sin(a) * 0.3, 1.0);
                }
            }
        }

        // 2) rising smoke column
        double height = Math.min(age * 0.7 * s, 26 * s);
        double width = (1.2 + age * 0.03) * s;
        w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.5, p.z, 6, width, 0.3, width, 0.02);
        for (int i = 0; i < 3; i++) {
            double y = p.y + 0.5 + r.nextDouble() * height;
            w.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    p.x + (r.nextDouble() - 0.5) * width, y, p.z + (r.nextDouble() - 0.5) * width,
                    0, 0, 0.12, 0, 1.0);
        }
        // darker, dense core near the ground
        w.spawnParticles(ParticleTypes.SMOKE, p.x, p.y + 1.0, p.z, 8, width * 0.6, height * 0.3, width * 0.6, 0.02);

        // 3) mushroom cap on top
        if (age >= 15 && age < t.maxAge - 20) {
            double topY = p.y + 0.5 + height;
            double cap = (2.0 + (age - 15) * 0.08) * s;
            w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.x, topY, p.z, 8, cap, 0.6 * s, cap, 0.01);
            w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, topY, p.z, 2, cap * 0.7, 0.4, cap * 0.7, 0.01);
        }

        // 4) falling debris and sparks, the first ~second
        if (age < 25) {
            w.spawnParticles(t.dust, p.x, p.y + 2 * s, p.z, 4, 2.5 * s, 1.5 * s, 2.5 * s, 0.05);
            w.spawnParticles(ParticleTypes.LAVA, p.x, p.y + 1, p.z, 1, 1.5, 0.5, 1.5, 0.0);
        }
    }

    private ExplosionFx() {}
}
