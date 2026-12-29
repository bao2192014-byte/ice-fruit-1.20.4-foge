package com.example.icefruit.client;

import com.example.icefruit.network.S2CSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class ClientPackets {
    public static void sync(S2CSync m) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (m.skating() && !ClientIceData.skating && player != null) {
            // Opening dash of Ice Skating.
            Vec3 dir = Vec3.directionFromRotation(0, player.getYRot()).scale(0.8);
            player.setDeltaMovement(dir.x, player.getDeltaMovement().y, dir.z);
        }
        ClientIceData.has = m.has();
        ClientIceData.energy = m.energy();
        ClientIceData.maxEnergy = m.maxEnergy();
        ClientIceData.mastery = m.mastery();
        ClientIceData.cooldowns = m.cooldowns();
        ClientIceData.skating = m.skating();
    }

    public static void flash(int ticks) { ClientIceData.flash = ticks; }
}
