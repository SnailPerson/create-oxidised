package dev.mrmulle.createoxidized;

import java.util.List;
import java.util.Set;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

// blocks only this loader supports, the other loader has its own version of this class
final class LoaderBlocks {
    static final List<String> BLOCK_IDS = List.of();
    static final Set<String> BLOCK_CLASSES = Set.of();

    private LoaderBlocks() {
    }

    static ItemStack creativeStack(Block block) {
        return new ItemStack(block);
    }
}
