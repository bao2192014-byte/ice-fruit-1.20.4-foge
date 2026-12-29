package com.example.icefruit.network;

import com.example.icefruit.client.ClientPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.DistExecutor;

/** Short frost tint on the caster's screen (cast impact or Logia dodge). */
public record S2CFlash(int ticks) {
    public void encode(FriendlyByteBuf buf) { buf.writeVarInt(ticks); }

    public static S2CFlash decode(FriendlyByteBuf buf) { return new S2CFlash(buf.readVarInt()); }

    public void handle(CustomPayloadEvent.Context ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.flash(ticks));
    }
}
