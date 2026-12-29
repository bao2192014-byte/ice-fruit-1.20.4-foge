package com.example.icefruit.entity;

import com.example.icefruit.ability.Combat;
import com.example.icefruit.block.TempBlocks;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Invisible wave that hugs the ground and raises spikes as it travels. */
public class IceSpikeProjectile extends IceProjectile {
    public IceSpikeProjectile(EntityType<? extends IceSpikeProjectile> type, Level level) { super(type, level); }

    @Override protected int lifetime() { return 16; }

    @Override
    protected void serverTick(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) level();
        BlockPos ground = findGround(level, BlockPos.containing(to));
        if (ground == null) { // wall or cliff: the wave stops
            discard();
            return;
        }
        // Follow the terrain up and down.
        setPos(from.x, ground.getY() + 0.2, from.z);

        TempBlocks blocks = TempBlocks.get(level);
        var spike = ModRegistry.ICE_SPIKE.get().defaultBlockState();
        blocks.place(level, ground, spike, 50);
        Vec3 dir = getDeltaMovement();
        int side = random.nextBoolean() ? 1 : -1;
        blocks.place(level, BlockPos.containing(to.x - dir.z * side, ground.getY(), to.z + dir.x * side), spike, 40);

        Vec3 top = Vec3.atCenterOf(ground);
        Combat.particles(level, ParticleTypes.SNOWFLAKE, top, 10, 0.4, 0.08);
        if (tickCount % 3 == 0)
            level.playSound(null, ground, ModRegistry.S_SURGE.get(), SoundSource.PLAYERS, 0.7F, 1.5F);

        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(ground).inflate(1.3, 1.5, 1.3), e -> Combat.canHit(owner, e))) {
            if (!hit.add(t.getId())) continue;
            if (Combat.damage(owner, t, level.damageSources().indirectMagic(this, owner), 8F)) {
                Combat.knock(t, dir, 0.1, 0.65); // launch for follow-ups
                Combat.freeze(t, 30, 0);
            }
        }
    }

    /** First open block with solid footing, at most 2 up or 3 down. */
    private BlockPos findGround(ServerLevel level, BlockPos at) {
        for (int dy = 2; dy >= -3; dy--) {
            BlockPos p = at.above(dy);
            BlockPos below = p.below();
            if (level.getBlockState(p).canBeReplaced()
                    && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) return p;
        }
        return null;
    }
}
