package com.example.icefruit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class IceFloorBlock extends Block {
    public IceFloorBlock(Properties p) { super(p); }

    /** Safety net: remove any temporary block the manager no longer knows about. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!TempBlocks.get(level).isTracked(pos)) level.removeBlock(pos, false);
    }
}
