package com.thesummoner.client;

import com.thesummoner.entity.ScholarEntity;
import com.thesummoner.entity.SummonableDemon;
import com.thesummoner.network.DemonTargetPayload;
import com.thesummoner.network.ToggleTargetingPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Modo de mira: G liga, o olhar escolhe o alvo à distância e o clique direito marca. */
public final class DemonTargeting {

    public static final double RANGE = 48.0D;

    private static boolean targeting;

    private DemonTargeting() {
    }

    public static boolean isTargeting() {
        return targeting;
    }

    public static void toggle() {
        if (DemonHud.selectedDemon() == null) {
            set(false);
            return;
        }
        set(!targeting);
    }

    public static void set(boolean value) {
        targeting = value && DemonHud.selectedDemon() != null;
        ClientPlayNetworking.send(new ToggleTargetingPayload(targeting));
    }

    public static boolean tryMark(Entity entity) {
        if (!targeting) {
            return false;
        }
        var demon = DemonHud.selectedDemon();
        if (demon == null || !(entity instanceof LivingEntity living) || !isValidTarget(living)) {
            return true;
        }
        ClientPlayNetworking.send(new DemonTargetPayload(demon.getBondId(), entity.getId()));
        targeting = false;
        ClientPlayNetworking.send(new ToggleTargetingPayload(false));
        return true;
    }

    public static boolean tryMarkLooked() {
        if (!targeting) {
            return false;
        }
        LivingEntity looked = lookedTarget(Minecraft.getInstance());
        if (looked != null) {
            return tryMark(looked);
        }
        return true;
    }

    public static boolean tryMarkCrosshair() {
        return tryMarkLooked();
    }

    @Nullable
    public static LivingEntity lookedTarget(Minecraft client) {
        if (client.player == null || client.level == null) {
            return null;
        }
        Player player = client.player;
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(RANGE));
        AABB box = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player, start, end, box, DemonTargeting::isValidTarget, RANGE * RANGE);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity living)) {
            return null;
        }
        HitResult block = player.pick(RANGE, 0.0F, false);
        if (block.getType() != HitResult.Type.MISS
                && start.distanceToSqr(block.getLocation()) + 0.25D < start.distanceToSqr(hit.getLocation())) {
            return null;
        }
        return living;
    }

    public static boolean isValidTarget(Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || !living.isPickable()) {
            return false;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && living == client.player) {
            return false;
        }
        if (living instanceof ScholarEntity || living instanceof Villager) {
            return false;
        }
        if (living instanceof SummonableDemon demon && client.player != null && demon.isOwnedBy(client.player)) {
            return false;
        }
        return true;
    }

    public static void reset() {
        targeting = false;
    }
}
