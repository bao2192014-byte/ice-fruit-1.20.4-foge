package com.example.icefruit.network;

import com.example.icefruit.ability.Abilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** The client only says which key it pressed. The server decides everything else. */
public record C2SAbility(int slot) {
    public void encode(FriendlyByteBuf buf) { buf.writeByte(slot); }

    public static C2SAbility decode(FriendlyByteBuf buf) { return new C2SAbility(buf.readByte()); }

    public void handle(CustomPayloadEvent.Context ctx) {
        ServerPlayer player = ctx.getSender();
        if (player != null) Abilities.tryCast(player, slot);
    }
}
