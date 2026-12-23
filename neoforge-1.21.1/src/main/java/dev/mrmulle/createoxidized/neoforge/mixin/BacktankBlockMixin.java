package dev.mrmulle.createoxidized.neoforge.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import dev.mrmulle.createoxidized.CreateOxidizedCommon;
import dev.mrmulle.createoxidized.OxidationItemData;
import dev.mrmulle.createoxidized.OxidationProperties;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// backtanks drop their armor item instead of the block's own item so BlockMixin misses them
// they also remember the item they were placed from, including its old stage
@Mixin(BacktankBlock.class)
public abstract class BacktankBlockMixin {
    @ModifyReturnValue(method = "getDrops", at = @At("RETURN"))
    private List<ItemStack> createoxidized$writeStageToDrops(
        List<ItemStack> drops,
        BlockState state,
        LootParams.Builder params
    ) {
        for (ItemStack drop : drops) {
            if (drop.getItem() instanceof BacktankItem) {
                createoxidized$writeStage(drop, state);
            }
        }
        return drops;
    }

    // taking the tank with an empty hand uses this too, not only pick block
    @ModifyReturnValue(method = "getCloneItemStack", at = @At("RETURN"))
    private ItemStack createoxidized$writeStageToPickedUpTank(
        ItemStack stack,
        LevelReader level,
        BlockPos pos,
        BlockState state
    ) {
        createoxidized$writeStage(stack, state);
        return stack;
    }

    @Unique
    private static void createoxidized$writeStage(ItemStack stack, BlockState state) {
        // netherite tanks share this class but arent in the tag
        if (!OxidationProperties.isOxidizable(state)) {
            return;
        }
        if (CreateOxidizedCommon.clutterReducer3000()) {
            OxidationItemData.write(stack, OxidationStage.UNAFFECTED, false);
        } else {
            OxidationItemData.writeFromBlockState(stack, state);
        }
    }
}
