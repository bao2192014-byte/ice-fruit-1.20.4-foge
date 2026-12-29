package com.example.icefruit.event;

import com.example.icefruit.IceFruitMod;
import com.example.icefruit.capability.IceData;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IceFruitMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {
    @SubscribeEvent
    public static void capabilities(RegisterCapabilitiesEvent e) { e.register(IceData.class); }
}
