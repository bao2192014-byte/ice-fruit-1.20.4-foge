package com.example.icefruit;

import com.example.icefruit.network.Network;
import com.example.icefruit.registry.ModRegistry;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(IceFruitMod.MODID)
public class IceFruitMod {
    public static final String MODID = "icefruit";

    public IceFruitMod() {
        ModRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        Network.register();
    }
}
