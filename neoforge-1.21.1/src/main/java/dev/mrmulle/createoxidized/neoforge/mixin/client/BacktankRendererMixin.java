package dev.mrmulle.createoxidized.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import dev.mrmulle.createoxidized.neoforge.client.BacktankShafts;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// the block renderer, the flywheel visual and the worn tank all get their shaft from here
@Mixin(BacktankRenderer.class)
public abstract class BacktankRendererMixin {
    @ModifyReturnValue(method = "getShaftModel", at = @At("RETURN"))
    private static PartialModel createoxidized$shaftForStage(
        PartialModel original,
        BlockState state
    ) {
        return BacktankShafts.forState(state, original);
    }
}
