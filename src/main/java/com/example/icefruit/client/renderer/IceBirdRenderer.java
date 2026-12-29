package com.example.icefruit.client.renderer;

import com.example.icefruit.entity.IceBirdEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IceBirdRenderer extends BlockModelRenderer<IceBirdEntity> {
    public IceBirdRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(IceBirdEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        BlockState body = Blocks.PACKED_ICE.defaultBlockState();
        BlockState dark = Blocks.BLUE_ICE.defaultBlockState();
        BlockState clear = Blocks.ICE.defaultBlockState();
        float flap = Mth.sin((e.tickCount + partial) * 0.7F) * 28F;

        pose.pushPose();
        pose.translate(0, 0.6, 0);
        pose.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(-e.getXRot()));
        box(pose, buf, body, 0, 0, 0, 0.7F, 0.6F, 1.5F);
        box(pose, buf, body, 0, 0.25F, 0.95F, 0.45F, 0.45F, 0.5F);   // head
        box(pose, buf, dark, 0, 0.2F, 1.35F, 0.16F, 0.14F, 0.4F);    // beak
        box(pose, buf, dark, 0, 0.62F, 0.85F, 0.08F, 0.35F, 0.25F);  // crest
        for (int i = -1; i <= 1; i++)                                // tail plumes
            box(pose, buf, clear, i * 0.3F, 0, -1.4F - (i == 0 ? 0.3F : 0), 0.18F, 0.06F, 1.4F);

        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 0.3F, 0.1F, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(side * flap));
            box(pose, buf, body, side * 0.6F, 0, 0.15F, 1.2F, 0.16F, 0.8F);
            box(pose, buf, clear, side * 1.6F, 0, -0.1F, 0.9F, 0.1F, 0.6F);
            box(pose, buf, dark, side * 2.3F, 0, -0.4F, 0.6F, 0.06F, 0.3F);
            pose.popPose();
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }
}
