package com.example.icefruit.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Amplifier 0 = rooted. Amplifier 1 = encased (no movement on any axis). Logic lives in ServerEvents. */
public class FrozenEffect extends MobEffect {
    public FrozenEffect() {
        super(MobEffectCategory.HARMFUL, 0x9BE7FF);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "7c0b7d6e-3b1a-4d54-9c55-2f6f2a9a1c11",
                -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
