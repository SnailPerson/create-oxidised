package dev.mrmulle.createoxidized.neoforge;

import java.util.Optional;

import dev.mrmulle.createoxidized.OxidationItemData;
import dev.mrmulle.createoxidized.OxidationItemData.StoredState;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

final class NeoForgeItemDataAdapter implements OxidationItemData.Adapter {
    // 1.21 moved item nbt into data components but the contents stay the same
    private static final String STAGE_KEY = "CreateOxidizedStage";
    private static final String WAXED_KEY = "CreateOxidizedWaxed";
    private static final String VARIANT_NAME = "item.createoxidized.variant.";

    @Override
    public Optional<StoredState> read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return Optional.empty();
        }
        CompoundTag tag = data.copyTag();
        if (!tag.contains(STAGE_KEY)) {
            return Optional.empty();
        }
        return Optional.of(new StoredState(
            OxidationStage.fromSerializedName(tag.getString(STAGE_KEY)),
            tag.getBoolean(WAXED_KEY)
        ));
    }

    @Override
    public void write(ItemStack stack, StoredState state) {
        // the item might already have a stage, without this it ends up as "Weathered Exposed ..."
        removeVariantName(stack);
        if (state.stage() == OxidationStage.UNAFFECTED && !state.waxed()) {
            // back to a normal Create item so it stacks with the others again
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.remove(STAGE_KEY);
                tag.remove(WAXED_KEY);
            });
            return;
        }
        // grab the Create name before adding our stage prefix to it
        Component baseName = stack.getHoverName();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString(STAGE_KEY, state.stage().getSerializedName());
            tag.putBoolean(WAXED_KEY, state.waxed());
        });
        stack.set(
            DataComponents.CUSTOM_NAME,
            variantName(baseName, state)
        );
    }

    private static void removeVariantName(ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null
            || !(name.getContents() instanceof TranslatableContents contents)
            || !contents.getKey().startsWith(VARIANT_NAME)
            || contents.getArgs().length != 1) {
            return;
        }
        // plain text names come back from saves as a string instead of a component
        Object argument = contents.getArgs()[0];
        Component baseName = argument instanceof Component component
            ? component
            : Component.literal(String.valueOf(argument));
        stack.remove(DataComponents.CUSTOM_NAME);
        // names the player set on an anvil should survive
        if (!baseName.getString().equals(stack.getHoverName().getString())) {
            stack.set(DataComponents.CUSTOM_NAME, baseName);
        }
    }

    private static Component variantName(Component baseName, StoredState state) {
        String key = VARIANT_NAME
            + (state.waxed() ? "waxed." : "")
            + state.stage().getSerializedName();
        return Component.translatable(key, baseName)
            .withStyle(style -> style.withItalic(false));
    }
}
