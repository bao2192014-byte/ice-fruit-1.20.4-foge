package com.example.icefruit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every temporary block goes through here. The original state is saved with the world,
 * so blocks are restored even after a crash, restart or chunk unload.
 */
public class TempBlocks extends SavedData {
    private static final String NAME = "icefruit_temp_blocks";
    private static final int MAX = 6000;

    private record Entry(BlockState original, BlockState placed, long expires) {}

    private final Map<BlockPos, Entry> entries = new LinkedHashMap<>();

    public static TempBlocks get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TempBlocks::new, tag -> load(level, tag), null), NAME);
    }

    public boolean isTracked(BlockPos pos) { return entries.containsKey(pos); }

    /** Places a temporary block only into air, fluids or replaceable plants. */
    public boolean place(ServerLevel level, BlockPos pos, BlockState state, int ttl) {
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos)) return false;
        BlockPos key = pos.immutable();
        long expires = level.getGameTime() + ttl;
        Entry old = entries.get(key);
        BlockState current = level.getBlockState(key);
        if (old != null) {
            entries.put(key, new Entry(old.original, state, Math.max(expires, old.expires)));
            level.setBlock(key, state, 3);
        } else {
            if (entries.size() >= MAX || level.getBlockEntity(key) != null || !current.canBeReplaced()
                    // Two-tall plants would lose their other half for good.
                    || current.getBlock() instanceof DoublePlantBlock) return false;
            entries.put(key, new Entry(current, state, expires));
            level.setBlock(key, state, 3);
        }
        setDirty();
        return true;
    }

    public void tick(ServerLevel level) {
        if (!entries.isEmpty()) restore(level, level.getGameTime());
    }

    public void restoreAll(ServerLevel level) { restore(level, Long.MAX_VALUE); }

    private void restore(ServerLevel level, long now) {
        List<BlockPos> due = new ArrayList<>();
        entries.forEach((pos, e) -> {
            // Unloaded chunks stay queued and are restored as soon as they load again.
            if (e.expires <= now && level.hasChunkAt(pos)) due.add(pos);
        });
        for (BlockPos pos : due) {
            Entry e = entries.remove(pos);
            BlockState current = level.getBlockState(pos);
            if (current.is(e.placed.getBlock()) || current.isAir()) {
                if (current.is(e.placed.getBlock())) level.levelEvent(2001, pos, Block.getId(current));
                level.setBlock(pos, e.original, 3);
            }
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        entries.forEach((pos, e) -> {
            CompoundTag c = new CompoundTag();
            c.putLong("pos", pos.asLong());
            c.put("original", NbtUtils.writeBlockState(e.original));
            c.put("placed", NbtUtils.writeBlockState(e.placed));
            c.putLong("expires", e.expires);
            list.add(c);
        });
        tag.put("blocks", list);
        return tag;
    }

    private static TempBlocks load(ServerLevel level, CompoundTag tag) {
        TempBlocks data = new TempBlocks();
        var lookup = level.holderLookup(Registries.BLOCK);
        for (Tag t : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            data.entries.put(BlockPos.of(c.getLong("pos")), new Entry(
                    NbtUtils.readBlockState(lookup, c.getCompound("original")),
                    NbtUtils.readBlockState(lookup, c.getCompound("placed")),
                    c.getLong("expires")));
        }
        return data;
    }
}
