package dev.mrmulle.createoxidized.neoforge.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.mrmulle.createoxidized.CreateOxidizedCommon;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

// the straps of a worn backtank have copper buckles that come from the armor texture
public final class WornBacktankTextures {
    private static final ResourceLocation CREATE_TEXTURE = ResourceLocation.fromNamespaceAndPath("create",
            "textures/models/armor/copper_diving_layer_1.png");

    private WornBacktankTextures() {
    }

    public static ResourceLocation forStage(OxidationStage stage) {
        return location(stage.getSerializedName());
    }

    static void reload(ResourceManager resources) {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        for (int stage = 0; stage < RecoloredCopperSource.STAGES.length; stage++) {
            ResourceLocation location = location(RecoloredCopperSource.STAGES[stage]);
            if (resources.getResource(location).isPresent()) {
                // a resource pack has its own version, the game loads that one by itself
                textures.release(location);
                continue;
            }
            NativeImage image = RecoloredCopperSource.recolored(resources, CREATE_TEXTURE, stage, 40F, false, 64, 32);
            if (image != null) {
                textures.register(location, new DynamicTexture(image));
            }
        }
    }

    private static ResourceLocation location(String stage) {
        return ResourceLocation.fromNamespaceAndPath(CreateOxidizedCommon.MOD_ID,
                "textures/models/armor/" + stage + "_copper_diving_layer_1.png");
    }
}
