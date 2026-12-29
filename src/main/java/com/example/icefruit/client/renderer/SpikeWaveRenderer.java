package com.example.icefruit.client.renderer;

import com.example.icefruit.entity.IceSpikeProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Blocks;

public class SpikeWaveRenderer extends BlockModelRenderer<IceSpikeProjectile> {
    public SpikeWaveRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(IceSpikeProjectile e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        // The leading crest; the trail itself is made of spike blocks.
        var ice = Blocks.PACKED_ICE.defaultBlockState();
        box(pose, buf, ice, 0, 0.3F, 0, 0.6F, 0.6F, 0.6F);
        box(pose, buf, ice, 0, 0.85F, 0, 0.35F, 0.6F, 0.35F);
        box(pose, buf, ice, 0, 1.35F, 0, 0.14F, 0.5F, 0.14F);
        super.render(e, yaw, partial, pose, buf, light);
    }
}
