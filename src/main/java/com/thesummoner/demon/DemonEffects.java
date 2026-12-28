package com.thesummoner.demon;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Efeitos visuais e etapas agendadas dos ataques demoníacos. */
public final class DemonEffects {

    public interface Animation {
        /** Retorna false quando a animação termina. */
        boolean tick(int age);
    }

    private static final List<Running> ACTIVE = new ArrayList<>();
    private static final List<Running> QUEUED = new ArrayList<>();

    private DemonEffects() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ACTIVE.addAll(QUEUED);
            QUEUED.clear();
            Iterator<Running> it = ACTIVE.iterator();
            while (it.hasNext()) {
                Running running = it.next();
                if (running.delay > 0) {
                    running.delay--;
                    continue;
                }
                if (!running.animation.tick(running.age++)) {
                    it.remove();
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ACTIVE.clear();
            QUEUED.clear();
        });
    }

    public static void animate(Animation animation) {
        QUEUED.add(new Running(animation, 0));
    }

    public static void later(int delay, Runnable action) {
        QUEUED.add(new Running(age -> {
            action.run();
            return false;
        }, delay));
    }

    /** Repete uma ação a cada intervalo durante a duração informada. */
    public static void repeat(int duration, int interval, java.util.function.IntConsumer action) {
        animate(age -> {
            if (age % interval == 0) {
                action.accept(age);
            }
            return age < duration;
        });
    }

    public static ParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(rgb, size);
    }

    public static ParticleOptions blocks(Block block) {
        return new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
    }

    public static void dot(ServerLevel level, ParticleOptions particle, Vec3 at) {
        level.sendParticles(particle, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    public static void burst(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread, double speed) {
        level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread * 0.7D, spread, speed);
    }

    public static void shoot(ServerLevel level, ParticleOptions particle, Vec3 at, Vec3 velocity) {
        level.sendParticles(particle, at.x, at.y, at.z, 0, velocity.x, velocity.y, velocity.z, 1.0D);
    }

    public static void line(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to, double spacing) {
        Vec3 delta = to.subtract(from);
        int steps = Math.max(1, (int) (delta.length() / spacing));
        for (int i = 0; i <= steps; i++) {
            dot(level, particle, from.add(delta.scale(i / (double) steps)));
        }
    }

    public static void ring(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0D) * i / points;
            dot(level, particle, center.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius));
        }
    }

    public static void wave(ServerLevel level, ParticleOptions particle, Vec3 center, double radius) {
        animate(age -> {
            double r = radius * (age + 1) / 8.0D;
            ring(level, particle, center, r, (int) (12 + r * 6));
            return age < 7;
        });
    }

    public static void spiral(ServerLevel level, ParticleOptions particle, net.minecraft.world.entity.Entity around,
                              double radius, double height, int duration) {
        animate(age -> {
            if (!around.isAlive()) {
                return false;
            }
            double t = age / (double) duration;
            for (int arm = 0; arm < 3; arm++) {
                double angle = age * 0.55D + arm * (Math.PI * 2.0D / 3.0D);
                dot(level, particle, around.position().add(Math.cos(angle) * radius, t * height, Math.sin(angle) * radius));
            }
            return age < duration;
        });
    }

    public static void sphere(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int count) {
        double golden = Math.PI * (3.0D - Math.sqrt(5.0D));
        for (int i = 0; i < count; i++) {
            double y = 1.0D - (i / (double) Math.max(1, count - 1)) * 2.0D;
            double r = Math.sqrt(1.0D - y * y);
            double angle = golden * i;
            dot(level, particle, center.add(Math.cos(angle) * r * radius, y * radius, Math.sin(angle) * r * radius));
        }
    }

    /** Corte em arco na frente de quem ataca. */
    public static void slash(ServerLevel level, ParticleOptions particle, Vec3 center, Vec3 forward, double radius, double tilt) {
        Vec3 flat = new Vec3(forward.x, 0.0D, forward.z);
        flat = flat.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
        Vec3 side = new Vec3(-flat.z, 0.0D, flat.x);
        for (int i = 0; i <= 12; i++) {
            double t = i / 12.0D * 2.0D - 1.0D;
            Vec3 at = center.add(flat.scale(Math.cos(t) * radius)).add(side.scale(Math.sin(t) * radius)).add(0.0D, t * tilt, 0.0D);
            dot(level, particle, at);
        }
    }

    public static void claws(ServerLevel level, ParticleOptions particle, Vec3 center, Vec3 forward) {
        for (int i = -1; i <= 1; i++) {
            slash(level, particle, center.add(0.0D, i * 0.25D, 0.0D), forward, 0.8D, -0.5D);
        }
    }

    public static void lightning(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to) {
        RandomSource random = level.getRandom();
        Vec3 prev = from;
        int segments = 7;
        for (int i = 1; i <= segments; i++) {
            Vec3 next = from.lerp(to, i / (double) segments);
            if (i < segments) {
                next = next.add((random.nextDouble() - 0.5D) * 0.9D, (random.nextDouble() - 0.5D) * 0.9D,
                        (random.nextDouble() - 0.5D) * 0.9D);
            }
            line(level, particle, prev, next, 0.15D);
            prev = next;
        }
    }

    public static void cone(ServerLevel level, ParticleOptions particle, Vec3 origin, Vec3 dir, double length, int duration) {
        animate(age -> {
            RandomSource random = level.getRandom();
            for (int i = 0; i < 7; i++) {
                Vec3 spread = dir.add((random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.3D,
                        (random.nextDouble() - 0.5D) * 0.5D).normalize();
                double reach = length * (0.3D + random.nextDouble() * 0.7D);
                Vec3 at = origin.add(spread.scale(reach * Math.min(1.0D, (age + 3) / 8.0D)));
                shoot(level, particle, at, spread.scale(0.08D));
            }
            return age < duration;
        });
    }

    public static void trail(ServerLevel level, ParticleOptions particle, net.minecraft.world.entity.Entity entity, int duration) {
        animate(age -> {
            if (!entity.isAlive()) {
                return false;
            }
            burst(level, particle, entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D), 3,
                    Math.max(0.15D, entity.getBbWidth() * 0.35D), 0.01D);
            return age < duration;
        });
    }

    public static boolean blocked(ServerLevel level, Vec3 from, Vec3 to, net.minecraft.world.entity.Entity source) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)).getType()
                != HitResult.Type.MISS;
    }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    public static void sound(ServerLevel level, Vec3 at, Holder<SoundEvent> sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    private static final class Running {
        private final Animation animation;
        private int delay;
        private int age;

        private Running(Animation animation, int delay) {
            this.animation = animation;
            this.delay = delay;
        }
    }
}
