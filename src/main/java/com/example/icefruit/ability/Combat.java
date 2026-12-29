package com.example.icefruit.ability;

import com.example.icefruit.Config;
import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Combat {
    public static final String KNOCK = "icefruit_knock_until";
    public static final String NOFALL = "icefruit_nofall_until";
    public static final String SHATTER = "icefruit_shatter_at";
    public static final String CASTER = "icefruit_caster";

    public static boolean canHit(ServerPlayer owner, Entity e) {
        if (!(e instanceof LivingEntity l) || e == owner || !l.isAlive() || e instanceof ArmorStand) return false;
        if (owner.isAlliedTo(e)) return false;
        if (e instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID())) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && owner.canHarmPlayer(p);
        return true;
    }

    public static boolean damage(ServerPlayer owner, LivingEntity target, DamageSource source, float base) {
        int mastery = owner.getCapability(IceCapability.ICE).map(d -> d.mastery).orElse(1);
        float amount = (float) (base * (1 + mastery / 600.0) * Config.DAMAGE_MULT.get());
        target.invulnerableTime = 0; // lets multi-hits and combos connect
        boolean hit = target.hurt(source, amount);
        if (hit) owner.getCapability(IceCapability.ICE).ifPresent(d -> d.addMasteryXp(1));
        return hit;
    }

    /** Hard limits for every velocity this mod sets. */
    public static Vec3 clamp(Vec3 v) {
        double h = Math.sqrt(v.x * v.x + v.z * v.z);
        double k = h > 1.2 ? 1.2 / h : 1.0;
        return new Vec3(v.x * k, Math.max(-1.5, Math.min(0.8, v.y)), v.z * k);
    }

    /** Replaces (never adds to) the target's velocity. */
    public static void knock(LivingEntity target, Vec3 dir, double horizontal, double vertical) {
        Vec3 flat = new Vec3(dir.x, 0, dir.z);
        flat = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
        double scale = target.getBbWidth() > 3 ? 0.2 : 1.0; // bosses barely budge
        target.setDeltaMovement(clamp(new Vec3(flat.x * horizontal * scale, vertical * scale, flat.z * horizontal * scale)));
        target.hurtMarked = true;
        long now = target.level().getGameTime();
        target.getPersistentData().putLong(KNOCK, now + 8);
        target.getPersistentData().putLong(NOFALL, now + 100);
    }

    public static void freeze(LivingEntity target, int ticks, int amplifier) {
        if (target.getBbWidth() > 3) ticks /= 2;
        target.addEffect(new MobEffectInstance(ModRegistry.FROZEN.get(), ticks, amplifier, false, true, true));
    }

    public static void particles(ServerLevel level, ParticleOptions type, Vec3 p, int count, double spread, double speed) {
        level.sendParticles(type, p.x, p.y, p.z, count, spread, spread, spread, speed);
    }
}
