package com.example.icefruit.client;

import com.example.icefruit.IceFruitMod;
import com.example.icefruit.client.renderer.IceBirdRenderer;
import com.example.icefruit.client.renderer.IceSpearRenderer;
import com.example.icefruit.client.renderer.SpikeWaveRenderer;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IceFruitMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        for (KeyMapping key : ModKeyBindings.KEYS) e.register(key);
    }

    @SubscribeEvent
    public static void overlay(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("ice_hud", new IceHudOverlay());
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.ICE_SPEAR.get(), IceSpearRenderer::new);
        e.registerEntityRenderer(ModRegistry.ICE_BIRD.get(), IceBirdRenderer::new);
        e.registerEntityRenderer(ModRegistry.SPIKE_WAVE.get(), SpikeWaveRenderer::new);
    }
}
