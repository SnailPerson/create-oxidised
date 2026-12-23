package dev.mrmulle.createoxidized.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.BaseArmorItem;
import dev.mrmulle.createoxidized.OxidationItemData;
import dev.mrmulle.createoxidized.neoforge.client.WornBacktankTextures;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseArmorItem.class)
public abstract class BaseArmorItemMixin {
    @ModifyReturnValue(method = "getArmorTexture", at = @At("RETURN"))
    private ResourceLocation createoxidized$wornStraps(ResourceLocation original, ItemStack stack) {
        if (!(stack.getItem() instanceof BacktankItem)) {
            return original;
        }
        OxidationStage stage = OxidationItemData.read(stack)
            .map(OxidationItemData.StoredState::stage)
            .orElse(OxidationStage.UNAFFECTED);
        return stage == OxidationStage.UNAFFECTED ? original : WornBacktankTextures.forStage(stage);
    }
}
