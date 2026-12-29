package com.example.icefruit.item;

import com.example.icefruit.capability.IceCapability;
import com.example.icefruit.capability.IceData;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.List;

public class IceFruitItem extends Item {
    public IceFruitItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).food(
                new FoodProperties.Builder().nutrition(4).saturationMod(0.3F).alwaysEat().build()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Don't let someone who already has the power waste a second fruit.
        boolean has = player.getCapability(IceCapability.ICE).map(d -> d.hasIceFruit).orElse(false);
        if (has) return InteractionResultHolder.fail(player.getItemInHand(hand));
        return super.use(level, player, hand);
    }

    @Override
    public SoundEvent getEatingSound() {
        return ModRegistry.S_EAT.get();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            player.getCapability(IceCapability.ICE).ifPresent(d -> {
                d.hasIceFruit = true;
                d.energy = d.maxEnergy();
                IceData.sync(player);
            });
            ServerLevel server = player.serverLevel();
            server.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1, player.getZ(),
                    150, 0.5, 0.8, 0.5, 0.15);
            server.playSound(null, player.blockPosition(), ModRegistry.S_EPOCH.get(), SoundSource.PLAYERS, 1F, 1.4F);
            player.sendSystemMessage(Component.translatable("message.icefruit.eaten").withStyle(ChatFormatting.AQUA));
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.icefruit.type").withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("tooltip.icefruit.skills").withStyle(ChatFormatting.GRAY));
    }
}
