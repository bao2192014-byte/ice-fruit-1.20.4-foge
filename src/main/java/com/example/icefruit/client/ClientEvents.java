package com.example.icefruit.client;

import com.example.icefruit.IceFruitMod;
import com.example.icefruit.network.C2SAbility;
import com.example.icefruit.network.Network;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IceFruitMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static final double GLIDE_SPEED = 0.48;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        if (e.phase == TickEvent.Phase.START) {
            if (!ClientIceData.has) return;
            // F is also "swap offhand" in vanilla; the fruit takes priority while they share a key.
            for (KeyMapping key : ModKeyBindings.KEYS) {
                if (key.same(mc.options.keySwapOffhand)) {
                    while (mc.options.keySwapOffhand.consumeClick()) { }
                }
            }
            return;
        }

        if (mc.isPaused()) return;
        for (int i = 0; i < ClientIceData.cooldowns.length; i++)
            if (ClientIceData.cooldowns[i] > 0) ClientIceData.cooldowns[i]--;
        if (ClientIceData.flash > 0) ClientIceData.flash--;

        for (int i = 0; i < ModKeyBindings.KEYS.length; i++) {
            while (ModKeyBindings.KEYS[i].consumeClick()) {
                if (ClientIceData.has) Network.toServer(new C2SAbility(i));
            }
        }

        MobEffectInstance frozen = player.getEffect(ModRegistry.FROZEN.get());
        if (frozen != null && frozen.getAmplifier() >= 1) player.setDeltaMovement(Vec3.ZERO);
        else if (frozen == null && ClientIceData.skating) glide(player);
    }

    /** Player movement is client-driven, so the glide is applied here for smoothness. */
    private static void glide(LocalPlayer player) {
        Input input = player.input;
        Vec3 v = player.getDeltaMovement();
        Vec3 wish = new Vec3(input.leftImpulse, 0, input.forwardImpulse);
        double x = v.x, z = v.z;
        if (wish.lengthSqr() > 0.01) {
            Vec3 dir = wish.normalize().yRot((float) -Math.toRadians(player.getYRot()));
            x += (dir.x * GLIDE_SPEED - x) * 0.3;
            z += (dir.z * GLIDE_SPEED - z) * 0.3;
        } else if (player.onGround()) {
            x *= 1.5; // cancel part of ground friction so you keep sliding
            z *= 1.5;
        }
        double speed = Math.sqrt(x * x + z * z);
        if (speed > 0.8) {
            x *= 0.8 / speed;
            z *= 0.8 / speed;
        }
        player.setDeltaMovement(x, v.y, z);
    }

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent e) {
        if (!e.getEntity().hasEffect(ModRegistry.FROZEN.get())) return;
        Input i = e.getInput();
        i.leftImpulse = 0;
        i.forwardImpulse = 0;
        i.up = i.down = i.left = i.right = false;
        i.jumping = false;
        i.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ClientIceData.reset(); }
}
