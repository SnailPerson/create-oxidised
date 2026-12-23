package dev.mrmulle.createoxidized.neoforge.client;

// changes only the copper colored pixels, everything here is 0xAARRGGBB
final class CopperRecolor {
    private static final int[][] MAIN = {
        {0x6F4C42, 0x8E6557, 0xA97C6B, 0xC28F80, 0xD8A998}, // exposed
        {0x3E6350, 0x4F7F62, 0x64987A, 0x7BB291, 0x9CCDAE}, // weathered
        {0x2A6353, 0x38836C, 0x4AA187, 0x60BB9C, 0x83D6B8}  // oxidized
    };
    private static final int[][] PATCH = {
        {0x5F5A46, 0x787257, 0x918B6B, 0xA8A282, 0xC2BD9F},
        {0x5C6340, 0x747B4C, 0x8B935C, 0xA2AC73, 0xBCC592},
        {0x2F6E63, 0x3D8C7C, 0x4FA796, 0x68BEAC, 0x8DD8C6}
    };
    private static final float[] PATCH_AMOUNT = {0.30F, 0.35F, 0.25F};

    private CopperRecolor() {
    }

    // stage is 0 exposed, 1 weathered, 2 oxidized
    static int recolor(int argb, int x, int y, int stage, float maxHighlightHue) {
        if ((argb >>> 24) == 0) {
            return argb;
        }
        float r = (argb >> 16 & 255) / 255F;
        float g = (argb >> 8 & 255) / 255F;
        float b = (argb & 255) / 255F;
        float value = Math.max(r, Math.max(g, b));
        float chroma = value - Math.min(r, Math.min(g, b));
        // copper is a bright orange red, so red has to lead, then green, then blue
        if (value < 0.42F || chroma < 0.4F * value || r < g || g < b) {
            return argb;
        }
        float hue = 60F * (g - b) / chroma;
        if (hue < 5F || hue > (value > 0.8F ? maxHighlightHue : 21F)) {
            return argb;
        }
        float brightness = Math.min(1F, (0.3F * r + 0.59F * g + 0.11F * b - 0.28F) / 0.5F);
        float noise = (hash(x / 2, y / 2, stage) + hash(x, y, stage + 7)) / 2F;
        int[] ramp = noise < 0.5F - 0.5F * (float) Math.sqrt(1 - 2 * PATCH_AMOUNT[stage]) + 0.12F
                ? PATCH[stage] : MAIN[stage];
        return argb & 0xFF000000 | sample(ramp, Math.max(0F, brightness));
    }

    private static int sample(int[] ramp, float t) {
        float scaled = t * (ramp.length - 1);
        int low = Math.min((int) scaled, ramp.length - 2);
        float mix = scaled - low;
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = ramp[low] >> shift & 255;
            int to = ramp[low + 1] >> shift & 255;
            result |= Math.round(from + (to - from) * mix) << shift;
        }
        return result;
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535F;
    }
}
