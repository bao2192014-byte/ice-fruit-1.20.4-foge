package com.example.icefruit.ability;

import com.example.icefruit.Config;
import com.example.icefruit.block.TempBlocks;
import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.capability.IceData;
import com.example.icefruit.entity.IceBirdEntity;
import com.example.icefruit.entity.IceSpearEntity;
import com.example.icefruit.entity.IceSpikeProjectile;
import com.example.icefruit.network.Network;
import com.example.icefruit.network.S2CFlash;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Abilities {
    private static final int CAGE_TICKS = 60;

    public static void tryCast(ServerPlayer player, int slot) {
        if (slot < 0 || slot >= Ability.values().length) return;
        if (!player.isAlive() || player.isSpectator() || player.hasEffect(ModRegistry.FROZEN.get())) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> cast(player, d, Ability.values()[slot]));
    }

    private static void cast(ServerPlayer player, IceData d, Ability a) {
        if (!d.hasIceFruit) return;
        if (a == Ability.SKATE && d.isSkating) { // turning off is always free
            d.isSkating = false;
            IceData.sync(player);
            return;
        }
        if (d.cooldowns[a.ordinal()] > 0) return;
        if (Config.REQUIRE_MASTERY.get() && d.mastery < a.mastery) {
            player.displayClientMessage(Component.translatable("message.icefruit.mastery", a.mastery), true);
            return;
        }
        if (d.energy < a.energy) {
            player.displayClientMessage(Component.translatable("message.icefruit.energy"), true);
            return;
        }
        // Skating drains while active instead of charging up front.
        if (a != Ability.SKATE) d.energy -= a.energy;
        d.cooldowns[a.ordinal()] = a.cooldown;
        switch (a) {
            case SPEARS -> { d.spearsQueued = 3; d.spearDelay = 0; }
            case SURGE -> surge(player);
            case BIRD -> bird(player);
            case EPOCH -> epoch(player);
            case SKATE -> { d.isSkating = true; sound(player, ModRegistry.S_SPEAR.get(), 0.8F, 1.6F); }
        }
        IceData.sync(player);
    }

    private static void sound(ServerPlayer p, SoundEvent s, float volume, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, volume, pitch);
    }

    public static void fireSpear(ServerPlayer player, int index) {
        // Three lances: left, right, then dead centre.
        float yawOffset = index == 2 ? -2F : index == 1 ? 2F : 0F;
        Vec3 dir = Vec3.directionFromRotation(player.getXRot(), player.getYRot() + yawOffset);
        IceSpearEntity spear = new IceSpearEntity(ModRegistry.ICE_SPEAR.get(), player.level());
        spear.launch(player, player.getEyePosition().add(dir.scale(0.8)).add(0, -0.2, 0), dir.scale(3.0));
        player.level().addFreshEntity(spear);
        sound(player, ModRegistry.S_SPEAR.get(), 1F, 1.1F + index * 0.15F);
    }

    private static void surge(ServerPlayer player) {
        if (!player.onGround()) {
            player.setDeltaMovement(Combat.clamp(new Vec3(0, -1.0, 0)));
            player.hurtMarked = true;
            player.getPersistentData().putLong(Combat.NOFALL, player.level().getGameTime() + 60);
        }
        player.fallDistance = 0;
        Vec3 dir = Vec3.directionFromRotation(0, player.getYRot());
        IceSpikeProjectile wave = new IceSpikeProjectile(ModRegistry.SPIKE_WAVE.get(), player.level());
        wave.launch(player, player.position().add(dir.scale(1.2)).add(0, 0.2, 0), dir);
        player.level().addFreshEntity(wave);
        Combat.particles(player.serverLevel(), ParticleTypes.SNOWFLAKE, player.position(), 60, 1.0, 0.1);
        sound(player, ModRegistry.S_SURGE.get(), 1.4F, 0.8F);
    }

    private static void bird(ServerPlayer player) {
        Vec3 dir = player.getLookAngle();
        IceBirdEntity bird = new IceBirdEntity(ModRegistry.ICE_BIRD.get(), player.level());
        bird.launch(player, player.getEyePosition().add(dir.scale(2.0)).add(0, -0.6, 0), dir.scale(1.1));
        player.level().addFreshEntity(bird);
        sound(player, ModRegistry.S_BIRD.get(), 1.5F, 1.3F);
    }

    private static void epoch(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        TempBlocks blocks = TempBlocks.get(level);
        BlockPos centre = player.blockPosition();

        // Freeze water/lava surfaces and lay a frost field.
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-9, -3, -9), centre.offset(9, 2, 9))) {
            if (centre.distSqr(pos) > 81) continue;
            BlockState state = level.getBlockState(pos);
            if (!level.getBlockState(pos.above()).isAir()) continue;
            if (state.getBlock() instanceof LiquidBlock && state.getFluidState().isSource()) {
                blocks.place(level, pos, ModRegistry.ICE_FLOOR.get().defaultBlockState(), 120);
            } else if (state.isSolidRender(level, pos)) {
                blocks.place(level, pos.above(), Blocks.SNOW.defaultBlockState(), 100);
            }
        }

        AABB area = player.getBoundingBox().inflate(9, 4, 9);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> Combat.canHit(player, e) && e.distanceToSqr(player) <= 81)) {
            Combat.damage(player, t, level.damageSources().indirectMagic(player, player), 8F);
            if (!t.isAlive()) continue;
            t.setDeltaMovement(Vec3.ZERO);
            t.hurtMarked = true;
            Combat.freeze(t, CAGE_TICKS, 1);
            long end = level.getGameTime() + (t.getBbWidth() > 3 ? CAGE_TICKS / 2 : CAGE_TICKS);
            t.getPersistentData().putLong(Combat.SHATTER, end);
            t.getPersistentData().putUUID(Combat.CASTER, player.getUUID());
            if (t.getBbWidth() <= 3) encase(level, blocks, player, t);
        }

        for (int i = 0; i < 72; i++) { // expanding frost ring
            double a = i * Math.PI / 36;
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.3, player.getZ(),
                    0, Math.cos(a), 0.02, Math.sin(a), 0.9);
        }
        Combat.particles(level, ParticleTypes.EXPLOSION, player.position(), 8, 3.0, 0);
        sound(player, ModRegistry.S_EPOCH.get(), 2F, 0.6F);
        Network.toPlayer(player, new S2CFlash(16));
    }

    private static void encase(ServerLevel level, TempBlocks blocks, ServerPlayer caster, LivingEntity target) {
        AABB box = target.getBoundingBox().deflate(0.001);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (caster.getBoundingBox().intersects(new AABB(pos))) continue; // never wall in the caster
            blocks.place(level, pos, ModRegistry.ICE_CAGE.get().defaultBlockState(), CAGE_TICKS);
        }
    }
}
