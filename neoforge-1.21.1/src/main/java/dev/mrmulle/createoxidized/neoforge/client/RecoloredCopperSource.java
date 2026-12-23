package dev.mrmulle.createoxidized.neoforge.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FastColor;
import org.slf4j.Logger;

// recolors the player's own Create textures while resources load instead of shipping edited copies
// a normal png at textures/block/<stage>/<name>.png still wins, so resource packs can replace them
public final class RecoloredCopperSource implements SpriteSource {
    public static final RecoloredCopperSource INSTANCE = new RecoloredCopperSource();
    public static final SpriteSourceType TYPE = new SpriteSourceType(MapCodec.unit(INSTANCE));

    private static final Logger LOGGER = LogUtils.getLogger();
    static final String[] STAGES = {"exposed", "weathered", "oxidized"};

    private RecoloredCopperSource() {
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        addStages(resources, output, "link_details", 24F, true);
        addStages(resources, output, "copper_backtank", 40F, false);
    }

    private static void addStages(ResourceManager resources, Output output, String name, float maxHighlightHue,
            boolean link) {
        ResourceLocation sourceFile = ResourceLocation.fromNamespaceAndPath("create", "textures/block/" + name + ".png");
        for (int i = 0; i < STAGES.length; i++) {
            int stage = i;
            String path = "block/" + STAGES[i] + "/" + name;
            if (resources.getResource(ResourceLocation.fromNamespaceAndPath("createoxidized",
                    "textures/" + path + ".png")).isPresent()) {
                continue;
            }
            ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath("createoxidized", path);
            output.add(sprite, loader -> create(resources, sourceFile, sprite, stage, maxHighlightHue, link));
        }
    }

    private static SpriteContents create(ResourceManager resources, ResourceLocation sourceFile,
            ResourceLocation sprite, int stage, float maxHighlightHue, boolean link) {
        NativeImage image = recolored(resources, sourceFile, stage, maxHighlightHue, link, 32, 32);
        return image == null ? null : new SpriteContents(sprite,
                new FrameSize(image.getWidth(), image.getHeight()), image, ResourceMetadata.EMPTY);
    }

    // grid is the size Create uses, bigger resource pack textures get the same pattern
    static NativeImage recolored(ResourceManager resources, ResourceLocation sourceFile, int stage,
            float maxHighlightHue, boolean link, int gridWidth, int gridHeight) {
        Resource source = resources.getResource(sourceFile).orElse(null);
        if (source == null) {
            LOGGER.error("Can't make an oxidized version of {}: it is missing", sourceFile);
            return null;
        }
        NativeImage image;
        try (InputStream stream = source.open()) {
            image = NativeImage.read(stream);
        } catch (IOException e) {
            LOGGER.error("Can't make an oxidized version of {}: it could not be read", sourceFile, e);
            return null;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gridX = x * gridWidth / width;
                int gridY = y * gridHeight / height;
                if (link && isLamp(gridX, gridY)) {
                    continue;
                }
                // this only swaps red and blue so it works in both directions
                int argb = FastColor.ABGR32.fromArgb32(image.getPixelRGBA(x, y));
                int changed = CopperRecolor.recolor(argb, gridX, gridY, stage, maxHighlightHue);
                image.setPixelRGBA(x, y, FastColor.ABGR32.fromArgb32(changed));
            }
        }
        return image;
    }

    // the sockets and lamp are brass but their shading looks like copper
    private static boolean isLamp(int x, int y) {
        return x >= 12 && x < 16 && y < 16;
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
