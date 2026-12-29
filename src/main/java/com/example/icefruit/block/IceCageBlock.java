package com.example.icefruit.block;

import com.example.icefruit.entity.IceProjectile;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IceCageBlock extends IceFloorBlock {
    public IceCageBlock(Properties p) { super(p); }

    /** No outline, so melee follow-ups pass through to the frozen target. */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (ctx instanceof EntityCollisionContext e) {
            Entity entity = e.getEntity();
            if (entity instanceof IceProjectile) return Shapes.empty();
            if (entity instanceof LivingEntity l && l.hasEffect(ModRegistry.FROZEN.get())) return Shapes.empty();
        }
        return Shapes.block();
    }
}
