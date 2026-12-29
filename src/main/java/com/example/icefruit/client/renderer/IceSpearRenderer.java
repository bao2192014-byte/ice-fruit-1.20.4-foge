package com.example.icefruit.client.renderer;

import com.example.icefruit.entity.IceSpearEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IceSpearRenderer extends BlockModelRenderer<IceSpearEntity> {
    public IceSpearRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(IceSpearEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        BlockState core = Blocks.BLUE_ICE.defaultBlockState();
        BlockState shell = Blocks.PACKED_ICE.defaultBlockState();
        pose.pushPose();
        pose.translate(0, 0.2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(-e.getXRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(45));
        box(pose, buf, shell, 0, 0, -0.3F, 0.12F, 0.12F, 1.4F);  // shaft
        box(pose, buf, core, 0, 0, 0.55F, 0.26F, 0.26F, 0.35F);  // head
        box(pose, buf, core, 0, 0, 0.82F, 0.15F, 0.15F, 0.22F);
        box(pose, buf, core, 0, 0, 1.0F, 0.06F, 0.06F, 0.16F);   // point
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }
}
