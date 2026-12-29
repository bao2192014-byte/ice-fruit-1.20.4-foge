package com.example.icefruit.network;

import com.example.icefruit.IceFruitMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public class Network {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(new ResourceLocation(IceFruitMod.MODID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(C2SAbility.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SAbility::encode).decoder(C2SAbility::decode)
                .consumerMainThread(C2SAbility::handle).add();
        CHANNEL.messageBuilder(S2CSync.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSync::encode).decoder(S2CSync::decode)
                .consumerMainThread(S2CSync::handle).add();
        CHANNEL.messageBuilder(S2CFlash.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CFlash::encode).decoder(S2CFlash::decode)
                .consumerMainThread(S2CFlash::handle).add();
    }

    public static void toServer(Object msg) { CHANNEL.send(msg, PacketDistributor.SERVER.noArg()); }

    public static void toPlayer(ServerPlayer player, Object msg) {
        CHANNEL.send(msg, PacketDistributor.PLAYER.with(player));
    }
}
