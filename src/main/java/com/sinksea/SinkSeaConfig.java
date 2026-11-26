package com.sinksea;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 公开可调参数（{@code config/sink_sea-common.toml}）。
 *
 * <p>这些值原先写死在代码里，整合包作者无法调整；现在都放到配置文件，
 * 默认值等于之前的行为。</p>
 */
public final class SinkSeaConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /** 总开关：关掉后不注入群系（沉沦海只剩"沙漠标签"那条老路）。 */
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME = BUILDER
            .comment("是否把沉沦海注册为主世界群系（需要 TerraBlender）。关掉后不会出现 sink_sea 群系。")
            .define("enableBiome", true);

    /** 群系占比缩放：1.0 = 默认（约主世界 6%）；0.5 = 一半；2.0 = 两倍。 */
    public static final ModConfigSpec.DoubleValue BIOME_SLICE_SCALE = BUILDER
            .comment("群系气候切片的缩放系数：1.0 约 6% 主世界，0.5 约 3%，2.0 约 12%。")
            .defineInRange("biomeSliceScale", 1.0D, 0.1D, 4.0D);

    /** 沉没灯塔的区块间隔（越小越密）。 */
    public static final ModConfigSpec.IntValue LIGHTHOUSE_SPACING = BUILDER
            .comment("沉没灯塔的区块间隔（局部极大值半径）。默认 8：约每 289 区块一座。")
            .defineInRange("lighthouseSpacing", 8, 2, 32);

    /** 晶体洞的区块间隔。 */
    public static final ModConfigSpec.IntValue GEODE_SPACING = BUILDER
            .comment("晶体洞的区块间隔（局部极小值半径）。默认 2。")
            .defineInRange("geodeSpacing", 2, 1, 16);

    /** 客户端粒子清洗开关（只加开关，不改其它行为）。 */
    public static final ModConfigSpec.BooleanValue PARTICLE_CLEANSE = BUILDER
            .comment("在沉沦海群系里是否清理悬浮黑点粒子（客户端）。默认开启。")
            .define("particleCleanse", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private SinkSeaConfig() {
    }

    /** 配置尚未加载时的安全读取。 */
    public static boolean isLoaded() {
        return SPEC.isLoaded();
    }

    public static boolean enableBiome() {
        return !isLoaded() || ENABLE_BIOME.get();
    }

    public static double sliceScale() {
        return isLoaded() ? BIOME_SLICE_SCALE.get() : 1.0D;
    }

    public static int lighthouseSpacing() {
        return isLoaded() ? LIGHTHOUSE_SPACING.get() : 8;
    }

    public static int geodeSpacing() {
        return isLoaded() ? GEODE_SPACING.get() : 2;
    }

    public static boolean particleCleanse() {
        return !isLoaded() || PARTICLE_CLEANSE.get();
    }
}
