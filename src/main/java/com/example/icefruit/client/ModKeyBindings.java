package com.example.icefruit.client;

import com.example.icefruit.ability.Ability;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {
    private static final int[] DEFAULTS = {
            GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_F};
    public static final KeyMapping[] KEYS = new KeyMapping[DEFAULTS.length];

    static {
        Ability[] abilities = Ability.values();
        for (int i = 0; i < DEFAULTS.length; i++) {
            KEYS[i] = new KeyMapping("key.icefruit." + abilities[i].name().toLowerCase(java.util.Locale.ROOT),
                    KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, DEFAULTS[i], "key.categories.icefruit");
        }
    }
}
