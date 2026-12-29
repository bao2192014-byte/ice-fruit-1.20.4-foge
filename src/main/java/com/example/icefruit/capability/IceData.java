package com.example.icefruit.capability;

import com.example.icefruit.network.Network;
import com.example.icefruit.network.S2CSync;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

public class IceData {
    public static final int MAX_MASTERY = 600;

    public boolean hasIceFruit;
    public boolean isSkating;
    public int energy = 100;
    public int mastery = 1;
    public int masteryXp;
    public final int[] cooldowns = new int[5];
    // Transient combat state (deliberately not saved).
    public int spearsQueued;
    public int spearDelay;
    public long nextDodge;

    public int maxEnergy() { return 100 + mastery / 2; }

    public void addMasteryXp(int xp) {
        masteryXp += xp;
        while (masteryXp >= 3 && mastery < MAX_MASTERY) {
            masteryXp -= 3;
            mastery++;
        }
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putBoolean("hasIceFruit", hasIceFruit);
        t.putInt("energy", energy);
        t.putInt("mastery", mastery);
        t.putInt("masteryXp", masteryXp);
        t.putIntArray("cooldowns", cooldowns);
        return t;
    }

    public void load(CompoundTag t) {
        hasIceFruit = t.getBoolean("hasIceFruit");
        mastery = Math.max(1, t.getInt("mastery"));
        masteryXp = t.getInt("masteryXp");
        energy = Math.min(t.getInt("energy"), maxEnergy());
        int[] c = t.getIntArray("cooldowns");
        Arrays.fill(cooldowns, 0);
        System.arraycopy(c, 0, cooldowns, 0, Math.min(c.length, cooldowns.length));
        isSkating = false;
    }

    public static void sync(ServerPlayer player) {
        player.getCapability(IceCapability.ICE).ifPresent(d -> Network.toPlayer(player, new S2CSync(
                d.hasIceFruit, d.energy, d.maxEnergy(), d.mastery, d.cooldowns.clone(), d.isSkating)));
    }
}
