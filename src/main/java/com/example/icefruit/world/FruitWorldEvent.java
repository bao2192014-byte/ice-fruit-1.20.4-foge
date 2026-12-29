package com.example.icefruit.world;

import com.example.icefruit.Config;
import com.example.icefruit.IceFruitMod;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IceFruitMod.MODID)
public class FruitWorldEvent {
    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !Config.WORLD_EVENT.get()) return;
        if (e.getServer().getTickCount() % Config.EVENT_INTERVAL.get() != 0) return;
        ServerLevel level = e.getServer().getLevel(Level.OVERWORLD);
        if (level == null) return;
        for (ServerPlayer player : level.players()) {
            if (level.random.nextDouble() < Config.EVENT_CHANCE.get() && trySpawn(level, player)) return;
        }
    }

    /** Looks 24-64 blocks away for a loaded Frozen Peaks / Ice Spikes surface. */
    private static boolean trySpawn(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 24; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            int dist = 24 + level.random.nextInt(41);
            int x = player.getBlockX() + (int) (Math.cos(angle) * dist);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * dist);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            var biome = level.getBiome(pos);
            if (!biome.is(Biomes.FROZEN_PEAKS) && !biome.is(Biomes.ICE_SPIKES)) continue;
            ItemEntity fruit = new ItemEntity(level, x + 0.5, pos.getY() + 0.5, z + 0.5,
                    new ItemStack(ModRegistry.ICE_FRUIT.get()));
            fruit.setDeltaMovement(0, 0, 0);
            fruit.setGlowingTag(true);
            fruit.lifespan = 12000; // 10 minutes to find it
            level.addFreshEntity(fruit);
            level.getServer().getPlayerList().broadcastSystemMessage(Component
                    .translatable("message.icefruit.spawned", x, pos.getY(), z).withStyle(ChatFormatting.AQUA), false);
            return true;
        }
        return false;
    }
}
