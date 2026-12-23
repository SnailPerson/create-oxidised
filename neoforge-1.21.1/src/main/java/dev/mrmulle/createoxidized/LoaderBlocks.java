package dev.mrmulle.createoxidized;

import java.util.List;
import java.util.Set;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.armor.BacktankItem.BacktankBlockItem;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

// blocks only this loader supports, the other loader has its own version of this class
final class LoaderBlocks {
    static final List<String> BLOCK_IDS = List.of(
        "create:display_link",
        "create:stock_link",
        "create:copper_backtank"
    );
    static final Set<String> BLOCK_CLASSES = Set.of(
        "com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock",
        "com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock",
        "com.simibubi.create.content.equipment.armor.BacktankBlock"
    );

    private LoaderBlocks() {
    }

    static ItemStack creativeStack(Block block) {
        // the backtank block's own item is only a placeholder, players get the armor item
        if (block.asItem() instanceof BacktankBlockItem placeholder) {
            ItemStack stack = new ItemStack(placeholder.getActualItem());
            stack.set(AllDataComponents.BACKTANK_AIR, BacktankUtil.maxAirWithoutEnchants());
            return stack;
        }
        return new ItemStack(block);
    }
}
