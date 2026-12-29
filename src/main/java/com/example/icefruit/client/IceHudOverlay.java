package com.example.icefruit.client;

import com.example.icefruit.Config;
import com.example.icefruit.ability.Ability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class IceHudOverlay implements IGuiOverlay {
    private static final int W = 128, SLOT = 22, GAP = 3, BARS = 28;
    private static final int H = Ability.values().length * (SLOT + GAP) + BARS;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        if (ClientIceData.flash > 0) // frost tint
            g.fill(0, 0, width, height, (Math.min(ClientIceData.flash * 6, 90) << 24) | 0xAEE9FF);
        if (!ClientIceData.has) return;

        // Shrink if a large GUI scale leaves too little room.
        float scale = Math.min(1F, Math.min((height - 50F) / H, width * 0.3F / W));
        float x = width - W * scale - Config.HUD_X.get();
        float y = (height - H * scale) / 2F + Config.HUD_Y.get();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1F);
        int row = 0;
        for (Ability a : Ability.values()) {
            slot(g, mc.font, a, row);
            row += SLOT + GAP;
        }
        bars(g, mc.font, row);
        g.pose().popPose();
    }

    private void slot(GuiGraphics g, Font font, Ability a, int y) {
        int i = a.ordinal();
        int cd = ClientIceData.cooldowns[i];
        boolean active = a == Ability.SKATE && ClientIceData.skating;
        boolean noMastery = Config.REQUIRE_MASTERY.get() && ClientIceData.mastery < a.mastery;
        boolean noEnergy = !active && ClientIceData.energy < a.energy;
        boolean locked = noMastery || noEnergy;

        int border = active ? 0xFFFFFFFF : locked ? 0xFF8A3A3A : cd > 0 ? 0xFF4A6A7A : 0xFF9BE7FF;
        g.fill(0, y, W, y + SLOT, border);
        g.fill(1, y + 1, W - 1, y + SLOT - 1, locked ? 0xC0241A1E : active ? 0xC01D5A78 : 0xB00D2233);

        // Key badge follows the player's own key binding.
        g.fill(3, y + 3, 23, y + SLOT - 3, locked ? 0xFF4A3438 : 0xFF17455F);
        String key = ModKeyBindings.KEYS[i].getTranslatedKeyMessage().getString();
        if (font.width(key) > 18) key = font.plainSubstrByWidth(key, 18);
        g.drawCenteredString(font, key, 13, y + 7, 0xFFFFFFFF);
        g.drawString(font, a.title, 27, y + 3, locked ? 0xFF9A8A8A : 0xFFEAFBFF, true);

        String state;
        if (cd > 0) state = String.format(java.util.Locale.ROOT, "%.1fs", cd / 20F);
        else if (noMastery) state = "Mastery " + a.mastery;
        else if (noEnergy) state = "Energy " + a.energy;
        else if (a == Ability.SKATE) state = active ? "ON" : "Ready";
        else state = "Ready";

        if (cd > 0) { // vertical sweep drains as the cooldown recovers
            int fill = (int) Math.ceil((SLOT - 2) * Math.min(1F, cd / (float) a.cooldown));
            g.fill(1, y + SLOT - 1 - fill, W - 1, y + SLOT - 1, 0x90000000);
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 10); // keep the timer above the sweep
        g.drawString(font, state, 27, y + 12, locked ? 0xFFE07070 : cd > 0 ? 0xFFFFFFFF : 0xFF9BE7FF, true);
        g.pose().popPose();
    }

    private void bars(GuiGraphics g, Font font, int y) {
        g.fill(0, y, W, y + BARS, 0xB00D2233);
        g.drawString(font, "Energy " + ClientIceData.energy + "/" + ClientIceData.maxEnergy, 4, y + 3, 0xFFEAFBFF, true);
        float ratio = Math.min(1F, ClientIceData.energy / (float) Math.max(1, ClientIceData.maxEnergy));
        g.fill(4, y + 13, W - 4, y + 16, 0xFF1A3344);
        g.fill(4, y + 13, 4 + (int) ((W - 8) * ratio), y + 16, 0xFF5FD4FF);
        g.drawString(font, "Mastery " + ClientIceData.mastery, 4, y + 18, 0xFF9BE7FF, true);
    }
}
