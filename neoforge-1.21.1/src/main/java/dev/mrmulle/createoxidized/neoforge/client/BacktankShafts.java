package dev.mrmulle.createoxidized.neoforge.client;

import dev.mrmulle.createoxidized.CreateOxidizedCommon;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.mrmulle.createoxidized.OxidationProperties;
import dev.mrmulle.createoxidized.OxidationStage;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

// the spinning shaft has a copper band and its own model, so it needs one per stage
public final class BacktankShafts {
    private static final Map<OxidationStage, PartialModel> MODELS = new EnumMap<>(OxidationStage.class);

    static {
        for (OxidationStage stage : OxidationStage.values()) {
            if (stage != OxidationStage.UNAFFECTED) {
                MODELS.put(stage, PartialModel.of(ResourceLocation.fromNamespaceAndPath(
                        CreateOxidizedCommon.MOD_ID, "block/" + stage.getSerializedName() + "/copper_backtank/shaft")));
            }
        }
    }

    private BacktankShafts() {
    }

    // makes sure these exist before flywheel gathers all its partial models
    static void init() {
    }

    public static PartialModel forState(BlockState state, PartialModel original) {
        return OxidationProperties.isOxidizable(state)
                ? MODELS.getOrDefault(state.getValue(OxidationProperties.STAGE), original)
                : original;
    }
}
