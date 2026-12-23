package dev.mrmulle.createoxidized;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class CreativeTabContent {
    private CreativeTabContent() {
    }

    public static ItemStack icon() {
        ItemStack stack = new ItemStack(block("create:copper_casing"));
        OxidationItemData.write(stack, OxidationStage.OXIDIZED, false);
        return stack;
    }

    public static void populate(CreativeModeTab.Output output) {
        // missing addon ids just get skipped here so all compat can stay optional
        for (String id : OxidationProperties.ORDERED_BLOCK_IDS) {
            Block block = block(id);
            if (block == null || block.asItem().getDefaultInstance().isEmpty()) {
                continue;
            }

            if (CreateOxidizedCommon.clutterReducer3000()) {
                continue;
            }

            for (OxidationStage stage : OxidationStage.values()) {
                // the normal clean item already belongs to Create, no point adding it twice
                if (stage != OxidationStage.UNAFFECTED) {
                    add(output, block, stage, false);
                }
                add(output, block, stage, true);
            }
        }
    }

    private static void add(
        CreativeModeTab.Output output,
        Block block,
        OxidationStage stage,
        boolean waxed
    ) {
        ItemStack stack = LoaderBlocks.creativeStack(block);
        OxidationItemData.write(stack, stage, waxed);
        output.accept(stack);
    }

    private static Block block(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null || !BuiltInRegistries.BLOCK.containsKey(location)) {
            return null;
        }
        return BuiltInRegistries.BLOCK.get(location);
    }
}
