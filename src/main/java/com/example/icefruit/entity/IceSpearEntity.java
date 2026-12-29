package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class IceSpearEntity extends IceProjectile {
    public IceSpearEntity(EntityType<? extends IceSpearEntity> type, Level level) { super(type, level); }

    @Override protected int lifetime() { return 30; }

    @Override
    protected void serverTick(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) level();
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.6),
                        e -> {
                            AABB box = e.getBoundingBox().inflate(0.35);
                            return Combat.canHit(owner, e) && (box.contains(from) || box.clip(from, to).isPresent());
                        })
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
        Combat.particles(level, ParticleTypes.SNOWFLAKE, from, 4, 0.08, 0.01);

        if (target != null) {
            if (Combat.damage(owner, target, level.damageSources().indirectMagic(this, owner), 4F)) {
                Combat.knock(target, getDeltaMovement(), 0.18, 0.08);
                Combat.freeze(target, 10, 0); // hit-stun
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            shatter(level, target.getBoundingBox().getCenter());
        } else if (hitsWall(from, to)) {
            shatter(level, from);
        }
    }

    private void shatter(ServerLevel level, Vec3 at) {
        Combat.particles(level, ParticleTypes.ITEM_SNOWBALL, at, 20, 0.2, 0.1);
        level.playSound(null, at.x, at.y, at.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 0.8F, 1.5F);
        discard();
    }
}
