package com.example.icefruit.event;

import com.example.icefruit.Config;
import com.example.icefruit.IceFruitMod;
import com.example.icefruit.ability.Abilities;
import com.example.icefruit.ability.Ability;
import com.example.icefruit.ability.Combat;
import com.example.icefruit.block.TempBlocks;
import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.capability.IceData;
import com.example.icefruit.network.Network;
import com.example.icefruit.network.S2CFlash;
import com.example.icefruit.registry.ModRegistry;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = IceFruitMod.MODID)
public class ServerEvents {

    // ---------- capability lifecycle ----------
    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> e) {
        if (!(e.getObject() instanceof Player)) return;
        IceCapability.Provider provider = new IceCapability.Provider();
        e.addCapability(new ResourceLocation(IceFruitMod.MODID, "data"), provider);
        e.addListener(provider::invalidate);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        Player old = e.getOriginal();
        old.reviveCaps();
        if (!e.isWasDeath() || Config.KEEP_ON_DEATH.get()) {
            old.getCapability(IceCapability.ICE).ifPresent(from ->
                    e.getEntity().getCapability(IceCapability.ICE).ifPresent(to -> {
                        to.load(from.save());
                        if (e.isWasDeath()) {
                            to.energy = to.maxEnergy();
                            java.util.Arrays.fill(to.cooldowns, 0);
                        }
                    }));
        }
        old.invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) { resync(e.getEntity()); }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) { resync(e.getEntity()); }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { resync(e.getEntity()); }

    private static void resync(Player p) {
        if (p instanceof ServerPlayer sp) IceData.sync(sp);
    }

    // ---------- per-tick logic ----------
    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer player)) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> {
            if (!d.hasIceFruit || !player.isAlive()) return;
            for (int i = 0; i < d.cooldowns.length; i++) if (d.cooldowns[i] > 0) d.cooldowns[i]--;

            if (d.spearsQueued > 0 && d.spearDelay-- <= 0) {
                if (player.hasEffect(ModRegistry.FROZEN.get())) {
                    d.spearsQueued = 0; // being frozen interrupts the burst
                } else {
                    d.spearsQueued--;
                    d.spearDelay = 2;
                    Abilities.fireSpear(player, d.spearsQueued);
                }
            }

            if (d.isSkating) {
                player.fallDistance = 0;
                if (player.tickCount % 5 == 0) d.energy--;
                if (d.energy <= 0 || player.isPassenger() || player.hasEffect(ModRegistry.FROZEN.get())) {
                    d.energy = Math.max(0, d.energy);
                    d.isSkating = false;
                    d.cooldowns[Ability.SKATE.ordinal()] = Ability.SKATE.cooldown;
                    IceData.sync(player);
                }
                Combat.particles(player.serverLevel(), ParticleTypes.SNOWFLAKE,
                        player.position().add(0, 0.1, 0), 6, 0.25, 0.01);
                if (player.tickCount % 6 == 0)
                    player.level().playSound(null, player.blockPosition(), SoundEvents.SNOW_STEP,
                            SoundSource.PLAYERS, 0.8F, 1.6F);
            } else if (player.tickCount % 4 == 0 && d.energy < d.maxEnergy()) {
                d.energy++;
            }

            waterWalk(player, d.isSkating);
            if (player.tickCount % 10 == 0) IceData.sync(player);
        });
    }

    private static void waterWalk(ServerPlayer player, boolean skating) {
        if (player.isShiftKeyDown() || player.isInWater() || player.isInLava() || player.isPassenger()
                || player.getAbilities().flying || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        TempBlocks blocks = TempBlocks.get(level);
        BlockPos feet = BlockPos.containing(player.getX(), player.getY() - 0.2, player.getZ());
        int radius = skating ? 3 : 2;
        int depth = player.onGround() ? 0 : 1; // look one lower when airborne
        for (int dy = 0; dy >= -depth; dy--) {
            for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-radius, dy, -radius), feet.offset(radius, dy, radius))) {
                BlockState state = level.getBlockState(pos);
                boolean liquid = state.getBlock() instanceof LiquidBlock && state.getFluidState().isSource()
                        && level.getBlockState(pos.above()).isAir();
                if (liquid || state.is(ModRegistry.ICE_FLOOR.get()))
                    blocks.place(level, pos, ModRegistry.ICE_FLOOR.get().defaultBlockState(), 100);
            }
        }
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent e) {
        LivingEntity t = e.getEntity();
        if (!(t.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();

        MobEffectInstance frozen = t.getEffect(ModRegistry.FROZEN.get());
        if (frozen != null) {
            if (frozen.getAmplifier() >= 1) {
                t.setDeltaMovement(Vec3.ZERO);
                t.fallDistance = 0;
            } else if (t.getPersistentData().getLong(Combat.KNOCK) <= now) {
                Vec3 v = t.getDeltaMovement();
                t.setDeltaMovement(0, Math.min(v.y, 0), 0);
            }
            if (t instanceof Mob mob) mob.getNavigation().stop();
            t.setTicksFrozen(100); // frost tint and shiver
            if (t.tickCount % 10 == 0)
                Combat.particles(level, ParticleTypes.SNOWFLAKE, t.getBoundingBox().getCenter(), 6, 0.4, 0.01);
        }

        long shatterAt = t.getPersistentData().getLong(Combat.SHATTER);
        if (shatterAt == 0) return;
        if (now < shatterAt) {
            if (t.tickCount % 20 == 0) t.hurt(level.damageSources().freeze(), 1.5F);
            return;
        }
        t.getPersistentData().remove(Combat.SHATTER);
        // A stale tag (for example after a long unload) is just cleared.
        if (now - shatterAt > 20) return;
        Vec3 c = t.getBoundingBox().getCenter();
        Combat.particles(level, ParticleTypes.ITEM_SNOWBALL, c, 50, 0.6, 0.25);
        level.playSound(null, c.x, c.y, c.z, ModRegistry.S_SHATTER.get(), SoundSource.PLAYERS, 1.6F, 0.7F);
        if (t.getPersistentData().hasUUID(Combat.CASTER)
                && level.getPlayerByUUID(t.getPersistentData().getUUID(Combat.CASTER)) instanceof ServerPlayer owner) {
            Combat.damage(owner, t, level.damageSources().indirectMagic(owner, owner), 4F);
        }
    }

    @SubscribeEvent
    public static void jump(LivingEvent.LivingJumpEvent e) {
        LivingEntity t = e.getEntity();
        if (t.hasEffect(ModRegistry.FROZEN.get())) t.setDeltaMovement(t.getDeltaMovement().multiply(0, 0, 0));
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        LivingEntity t = e.getEntity();
        if (t.getPersistentData().getLong(Combat.NOFALL) > t.level().getGameTime()) e.setCanceled(true);
    }

    // ---------- frozen lock-out and Logia reflex ----------
    @SubscribeEvent
    public static void attackEntity(AttackEntityEvent e) {
        if (e.getEntity().hasEffect(ModRegistry.FROZEN.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void useItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getEntity().hasEffect(ModRegistry.FROZEN.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void attacked(LivingAttackEvent e) {
        DamageSource source = e.getSource();
        boolean melee = source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
                || source.is(DamageTypes.PLAYER_ATTACK);
        if (!melee || !(source.getEntity() instanceof LivingEntity attacker)) return;
        if (attacker.hasEffect(ModRegistry.FROZEN.get()) && !(attacker instanceof Player)) {
            e.setCanceled(true);
            return;
        }
        if (!Config.LOGIA.get() || !(e.getEntity() instanceof ServerPlayer player)) return;
        if (e.getAmount() >= Config.LOGIA_MAX_DAMAGE.get() || attacker.getMainHandItem().isEnchanted()) return;
        player.getCapability(IceCapability.ICE).ifPresent(d -> {
            long now = player.level().getGameTime();
            if (!d.hasIceFruit) return;
            if (now < d.nextDodge) {
                // Still inside the brief immunity window from the last dodge.
                if (d.nextDodge - now > 20) e.setCanceled(true);
                return;
            }
            d.nextDodge = now + 30;
            e.setCanceled(true);
            Combat.particles(player.serverLevel(), ParticleTypes.SNOWFLAKE,
                    player.getBoundingBox().getCenter(), 40, 0.4, 0.1);
            player.level().playSound(null, player.blockPosition(), ModRegistry.S_SHATTER.get(),
                    SoundSource.PLAYERS, 0.6F, 1.8F);
            Network.toPlayer(player, new S2CFlash(8));
        });
    }

    // ---------- temporary block cleanup ----------
    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel level) TempBlocks.get(level).tick(level);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent e) {
        for (ServerLevel level : e.getServer().getAllLevels()) TempBlocks.get(level).restoreAll(level);
    }

    // ---------- operator commands for testing ----------
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("icefruit").requires(s -> s.hasPermission(2))
                .then(Commands.literal("grant").executes(c -> edit(c.getSource(), d -> {
                    d.hasIceFruit = true;
                    d.energy = d.maxEnergy();
                })))
                .then(Commands.literal("remove").executes(c -> edit(c.getSource(), d -> {
                    d.hasIceFruit = false;
                    d.isSkating = false;
                })))
                .then(Commands.literal("mastery")
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, IceData.MAX_MASTERY))
                                .executes(c -> edit(c.getSource(), d -> {
                                    d.mastery = IntegerArgumentType.getInteger(c, "level");
                                    d.energy = d.maxEnergy();
                                })))));
    }

    private static int edit(CommandSourceStack source, Consumer<IceData> change)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        player.getCapability(IceCapability.ICE).ifPresent(change::accept);
        IceData.sync(player);
        source.sendSuccess(() -> Component.literal("Ice Fruit updated"), false);
        return 1;
    }
}
