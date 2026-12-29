package com.example.icefruit.network;

import com.example.icefruit.client.ClientPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.DistExecutor;

public record S2CSync(boolean has, int energy, int maxEnergy, int mastery, int[] cooldowns, boolean skating) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(has);
        buf.writeVarInt(energy);
        buf.writeVarInt(maxEnergy);
        buf.writeVarInt(mastery);
        buf.writeVarIntArray(cooldowns);
        buf.writeBoolean(skating);
    }

    public static S2CSync decode(FriendlyByteBuf buf) {
        return new S2CSync(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarIntArray(5), buf.readBoolean());
    }

    public void handle(CustomPayloadEvent.Context ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.sync(this));
    }
}
