package com.sinksea.world;

import net.minecraft.util.Mth;

/**
 * 沉沦海的几何形状。
 *
 * <p><b>海平面是恒定的一条平线</b>（{@link #SEA_LEVEL}）：它取在沙漠群系低点之下约 24～30 格，
 * 因此任何沙漠里水面都埋在沙层下面，且所有沉沦海的水面高度完全一致——相邻沙漠的海自然连成一体，
 * 不会被切成一块一块。地表起伏只影响海床深度（要深可以一直深到基岩层上方）。</p>
 */
public final class SinkSeaShape {
    /** 恒定海平面（平原线）：沙层之下约 24～30 格。 */
    public static final int SEA_LEVEL = 34;
    /** 水面之上的空气空腔基础高度（3–4 格）。 */
    public static final int AIR_GAP_MIN = 3;
    /** 空腔顶的“洞穴式隆起”：约三成位置会往上鼓出，最多再加这么多格。 */
    public static final int ROOF_BUMP = 9;
    public static final double ROOF_BUMP_THRESHOLD = 0.70D;
    /** 空腔顶盖至少要补多厚的砂岩。 */
    public static final int ROOF_SEAL = 4;
    /** 顶盖之上还要保留多少格沙岩（地表越低的沙漠，顶盖越厚，保证不露天）。 */
    public static final int ROOF_COVER = 10;
    /** 水深占比：0.35–1.0 的深度起伏，最深会顶到基岩层上方。 */
    public static final double MIN_DEPTH_RATIO = 0.35D;
    /** 世界最底一格基岩保留，其上方 2 格铺海床。 */
    public static final int SEABED_THICKNESS = 2;
    /** 沙漠边缘过渡带宽度比例：越大沙滩越长。 */
    public static final double SHORE_SOFTNESS = 0.5D;
    /** 判断「大型沙漠」时的采样半径。 */
    public static final int DESERT_SAMPLE_RADIUS = 40;

    private SinkSeaShape() {
    }

    /** 单个坐标柱的剖面。 */
    public record Column(int waterTop, int waterBottom, int ceilingY, double mask) {
        public boolean hasSea() {
            return this.mask > 0.01D && this.waterTop - this.waterBottom >= 3;
        }

        public int waterDepth() {
            return this.waterTop - this.waterBottom;
        }
    }

    /**
     * 计算某个坐标柱的剖面。水面永远是 {@link #SEA_LEVEL}，只有海床会随沙漠腹地程度变化。
     *
     * @param desertness 0..1，大型沙漠腹地程度（0 表示没有海）
     * @param minBuildHeight 世界最低层（-64）
     */
    public static Column column(long seed, int x, int z, double desertness, int terrainTop, int minBuildHeight) {
        // 边缘扰动：把群系程度用一层 40 格波长的噪声打散，
        // 于是海岸线不是一条沿群系边界的直边，而是深浅不一的滩地（会出现 3~10 格的浅水柱）。
        double edge = (noise(seed ^ 0x5EED_ED6EL, x, z, 1.0D / 40.0D) - 0.5D) * 0.35D;
        desertness = Math.max(0.0D, Math.min(1.0D, desertness + edge));
        if (desertness <= 0.01D) {
            return new Column(SEA_LEVEL, SEA_LEVEL, SEA_LEVEL, 0.0D);
        }
        int maxDepth = SEA_LEVEL - (minBuildHeight + 1 + SEABED_THICKNESS);

        double depthNoise = noise(seed ^ 0x5EED_2222L, x, z, 1.0D / 160.0D);
        double depthRatio = MIN_DEPTH_RATIO + (1.0D - MIN_DEPTH_RATIO) * depthNoise;
        // 沙漠腹地（desertness ≥ 0.7）就吃满最大水深，边缘才逐级变浅
        double depthMask = Math.min(1.0D, desertness * 1.2D);   // 平滑收口：岸边 0.44 也有 ~53% 深度，边界处渐变为 0
        int depth = (int) Math.round(maxDepth * depthRatio * depthMask);
        if (depth < 3) {
            return new Column(SEA_LEVEL, SEA_LEVEL, SEA_LEVEL, 0.0D);
        }
        int floor = SEA_LEVEL - depth;

        // 空腔顶：基础 3–4 格，约三成位置往上鼓成洞穴穹顶；靠近海岸时压到 1 格收口，
        // 这样岸边不会出现「水面之上一条笔直的 4 格高墙」。
        int baseGap = AIR_GAP_MIN + (int) Math.round(noise(seed ^ 0x5EED_D0D0L, x, z, 1.0D / 90.0D) * 1.2D);
        double roofNoise = noise(seed ^ 0x5EED_D00DL, x, z, 1.0D / 38.0D);
        int bump = roofNoise > ROOF_BUMP_THRESHOLD
                ? (int) Math.round((roofNoise - ROOF_BUMP_THRESHOLD) * (ROOF_BUMP / (1.0D - ROOF_BUMP_THRESHOLD)))
                : 0;
        // 短波长抖动：让顶盖表面不再是一整块平整岩板（不然从水里看像悬空的平台）
        int ripple = (int) Math.round((noise(seed ^ 0x5EED_D11DL, x, z, 1.0D / 9.0D) - 0.5D) * 4.0D);
        double shoreFade = Math.min(1.0D, Math.max(0.0D, (desertness - 0.20D) / 0.55D));   // 空腔也随海岸收口，避免上半段出现直墙
        int gap = Math.max(0, (int) Math.round((baseGap + bump + Math.max(0, ripple)) * shoreFade));   // 允许 0：岸边只有水、没有空腔
        return new Column(SEA_LEVEL, floor, SEA_LEVEL + gap, desertness);
    }

    /** 均匀分布的伪随机数 0..1（按坐标哈希，不是平滑噪声——用于“概率”判定）。 */
    public static double random01(long seed, int x, int z) {
        return hash01(seed, x, z);
    }

    /** 0..1 的平滑值噪声（双线性 + smoothstep），用于海床起伏与装饰分布。 */
    public static double noise(long seed, double x, double z, double scale) {
        double fx = x * scale;
        double fz = z * scale;
        int x0 = Mth.floor(fx);
        int z0 = Mth.floor(fz);
        double tx = fx - x0;
        double tz = fz - z0;
        tx = tx * tx * (3.0D - 2.0D * tx);
        tz = tz * tz * (3.0D - 2.0D * tz);
        double v00 = hash01(seed, x0, z0);
        double v10 = hash01(seed, x0 + 1, z0);
        double v01 = hash01(seed, x0, z0 + 1);
        double v11 = hash01(seed, x0 + 1, z0 + 1);
        return Mth.lerp(tz, Mth.lerp(tx, v00, v10), Mth.lerp(tx, v01, v11));
    }

    private static double hash01(long seed, int x, int z) {
        long h = seed;
        h = h * 6364136223846793005L + 1442695040888963407L;
        h ^= x * 0x9E3779B97F4A7C15L;
        h = h * 6364136223846793005L + x;
        h ^= z * 0xC2B2AE3D27D4EB4FL;
        h = h * 6364136223846793005L + z;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return (h >>> 11) * 0x1.0p-53;
    }

    /** 把「沙漠命中率」换算成 0..1 的沙漠腹地程度，边缘平滑过渡到沙滩。 */
    public static double desertnessFromHits(int hits, int total) {
        if (total <= 0) {
            return 0.0D;
        }
        double ratio = (double) hits / (double) total;
        double t = (ratio - (1.0D - SHORE_SOFTNESS)) / SHORE_SOFTNESS;
        return Mth.clamp(t, 0.0D, 1.0D);
    }
}
