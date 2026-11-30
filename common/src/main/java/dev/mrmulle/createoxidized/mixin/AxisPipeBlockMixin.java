package dev.mrmulle.createoxidized.mixin;

import com.simibubi.create.content.fluids.pipes.AxisPipeBlock;
import dev.mrmulle.createoxidized.OxidationProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AxisPipeBlock.class, remap = false)
abstract class AxisPipeBlockMixin {
    // same deal going back to a normal pipe, Create already sorted out the connections here
    @Inject(method = "toRegularPipe", at = @At("RETURN"), cancellable = true)
    private void createoxidized$keepRegularPipeOxidation(
        LevelAccessor level,
        BlockPos pos,
        BlockState previous,
        CallbackInfoReturnable<BlockState> callback
    ) {
        callback.setReturnValue(OxidationProperties.copyOxidation(previous, callback.getReturnValue()));
    }
}
