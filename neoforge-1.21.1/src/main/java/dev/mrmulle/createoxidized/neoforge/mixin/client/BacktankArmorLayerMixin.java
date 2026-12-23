package dev.mrmulle.createoxidized.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.armor.BacktankArmorLayer;
import dev.mrmulle.createoxidized.OxidationItemData;
import dev.mrmulle.createoxidized.OxidationProperties;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// the worn tank always renders the default state, so give it the stage of the item
@Mixin(BacktankArmorLayer.class)
public abstract class BacktankArmorLayerMixin {
    @ModifyExpressionValue(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;defaultBlockState()Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState createoxidized$wornStage(
        BlockState original,
        @Local(argsOnly = true) LivingEntity entity
    ) {
        if (!OxidationProperties.isOxidizable(original)) {
            return original;
        }
        OxidationStage stage = OxidationItemData.read(entity.getItemBySlot(EquipmentSlot.CHEST))
            .map(OxidationItemData.StoredState::stage)
            .orElse(OxidationStage.UNAFFECTED);
        return original.setValue(OxidationProperties.STAGE, stage);
    }
}
