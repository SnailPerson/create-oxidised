package dev.mrmulle.createoxidized.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import dev.mrmulle.createoxidized.OxidationProperties;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// tfmg replaces onWrenched at priority 1000, the hook needs a higher priority to attach there
@Mixin(value = FluidPipeBlock.class, priority = 1100, remap = false)
abstract class FluidPipeBlockMixin {
    // wrench makes a whole new blockstate for the window, bring the old patina and wax along
    @ModifyExpressionValue(
        method = "onWrenched",
        at = @At(value = "INVOKE", target = "Lcom/tterrag/registrate/util/entry/BlockEntry;getDefaultState()Lnet/minecraft/world/level/block/state/BlockState;")
    )
    private BlockState createoxidized$keepWindowOxidation(BlockState window, BlockState previous) {
        return OxidationProperties.copyOxidation(previous, window);
    }
}
