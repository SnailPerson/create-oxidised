package dev.mrmulle.createoxidized.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import dev.mrmulle.createoxidized.OxidationProperties;
import dev.mrmulle.createoxidized.OxidationStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public final class QuadRemapper {
    // baked vertices are just int arrays, uv happens to live in these two slots
    private static final int U_OFFSET = 4;
    private static final int V_OFFSET = 5;
    private static final ResourceLocation FLUID_VESSEL_WINDOW =
        ResourceLocation.tryParse("create_connected:block/fluid_container_window");
    private static final Set<String> OXIDIZABLE_TEXTURES = loadTextureManifest();
    private static final List<ResourceLocation> OXIDIZABLE_LOCATIONS = OXIDIZABLE_TEXTURES.stream()
        .map(ResourceLocation::tryParse)
        .toList();
    private static final ConcurrentHashMap<BakedQuad, Optional<ResourceLocation>> SOURCE_CACHE =
        new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<CacheKey, BakedQuad> CACHE = new ConcurrentHashMap<>();

    private QuadRemapper() {
    }

    public static List<BakedQuad> remap(List<BakedQuad> quads, BlockState state) {
        if (state == null || !OxidationProperties.hasProperties(state)) {
            return quads;
        }
        OxidationStage stage = state.getValue(OxidationProperties.STAGE);
        return remap(quads, stage);
    }

    public static List<BakedQuad> remap(List<BakedQuad> quads, OxidationStage stage) {
        if (stage == OxidationStage.UNAFFECTED || quads.isEmpty()) {
            return quads;
        }

        // models stay the same, only the sprite and its atlas coords get swapped
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            Optional<ResourceLocation> source = SOURCE_CACHE.computeIfAbsent(
                quad,
                value -> Optional.ofNullable(actualSource(value))
            );
            if (source.isEmpty()) {
                result.add(quad);
                continue;
            }
            result.add(CACHE.computeIfAbsent(
                new CacheKey(quad, stage),
                ignored -> remapQuad(quad, source.get(), stage)
            ));
        }
        return result;
    }

    private static ResourceLocation actualSource(BakedQuad quad) {
        TextureAtlasSprite declared = quad.getSprite();
        ResourceLocation declaredLocation = declared.contents().name();
        String declaredKey = declaredLocation.getNamespace() + ":" + declaredLocation.getPath();
        if (OXIDIZABLE_TEXTURES.contains(declaredKey)
            && containsAllUvs(declared, quad.getVertices())) {
            return declared.contents().name();
        }
        // connected models sometimes lie about their sprite after moving the uvs, so check the atlas
        for (ResourceLocation location : OXIDIZABLE_LOCATIONS) {
            TextureAtlasSprite candidate = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(location);
            if (candidate.contents().name().equals(location)
                && containsAllUvs(candidate, quad.getVertices())) {
                return location;
            }
        }
        return null;
    }

    private static boolean containsAllUvs(TextureAtlasSprite sprite, int[] vertices) {
        int stride = vertices.length / 4;
        float epsilon = 0.00001F;
        float minU = Math.min(sprite.getU0(), sprite.getU1()) - epsilon;
        float maxU = Math.max(sprite.getU0(), sprite.getU1()) + epsilon;
        float minV = Math.min(sprite.getV0(), sprite.getV1()) - epsilon;
        float maxV = Math.max(sprite.getV0(), sprite.getV1()) + epsilon;
        for (int vertex = 0; vertex < 4; vertex++) {
            int base = vertex * stride;
            float u = Float.intBitsToFloat(vertices[base + U_OFFSET]);
            float v = Float.intBitsToFloat(vertices[base + V_OFFSET]);
            if (u < minU || u > maxU || v < minV || v > maxV) {
                return false;
            }
        }
        return true;
    }

    private static BakedQuad remapQuad(BakedQuad quad, ResourceLocation source, OxidationStage stage) {
        String path = source.getPath();
        String textureRoot;
        if (path.startsWith("block/")) {
            path = path.substring("block/".length());
            textureRoot = "block/";
        } else if (path.startsWith("item/")) {
            path = path.substring("item/".length());
            textureRoot = "item/";
        } else {
            return quad;
        }
        String namespacePath = source.getNamespace().equals("create")
            ? ""
            : "compat/" + source.getNamespace() + "/";
        ResourceLocation targetLocation = ResourceLocation.tryParse(
            "createoxidized:" + textureRoot + stage.getSerializedName() + "/" + namespacePath + path
        );
        TextureAtlasSprite target = Minecraft.getInstance()
            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(targetLocation);
        if (!target.contents().name().equals(targetLocation)) {
            return quad;
        }
        TextureAtlasSprite sourceSprite = Minecraft.getInstance()
            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(source);
        // windows werre goofy so i fixed
        // old 40x32 window sits in the top left of the padded sheet
        boolean legacyWindow = FLUID_VESSEL_WINDOW.equals(source)
            && sourceSprite.contents().width() == 40 && sourceSprite.contents().height() == 32
            && target.contents().width() == 64 && target.contents().height() == 64;
        float uScale = legacyWindow ? 40.0F / 64.0F : 1.0F;
        float vScale = legacyWindow ? 32.0F / 64.0F : 1.0F;
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;

        for (int vertex = 0; vertex < 4; vertex++) {
            int base = vertex * stride;
            float oldU = Float.intBitsToFloat(vertices[base + U_OFFSET]);
            float oldV = Float.intBitsToFloat(vertices[base + V_OFFSET]);
            float localU = Math.max(0.0F, Math.min(16.0F, sourceSprite.getUOffset(oldU)));
            float localV = Math.max(0.0F, Math.min(16.0F, sourceSprite.getVOffset(oldV)));
            vertices[base + U_OFFSET] = Float.floatToRawIntBits(target.getU(localU * uScale));
            vertices[base + V_OFFSET] = Float.floatToRawIntBits(target.getV(localV * vScale));
        }

        return new BakedQuad(
            vertices,
            quad.getTintIndex(),
            quad.getDirection(),
            target,
            quad.isShade()
        );
    }

    private static Set<String> loadTextureManifest() {
        // keeping this as a generated text file is much nicer than a 300 texture java list
        InputStream stream = QuadRemapper.class.getResourceAsStream(
            "/assets/createoxidized/oxidizable_textures.txt"
        );
        if (stream == null) {
            return Collections.emptySet();
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return reader.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .collect(Collectors.toUnmodifiableSet());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read oxidation texture manifest", exception);
        }
    }

    private record CacheKey(BakedQuad quad, OxidationStage stage) {
    }
}

