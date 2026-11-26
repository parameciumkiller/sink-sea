package com.sinksea.compat;

import com.mojang.datafixers.util.Pair;
import com.sinksea.world.SinkSeaBiomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.VanillaParameterOverlayBuilder;

import java.util.function.Consumer;

/**
 * TerraBlender 区域：用<b>显式气候切片</b>把沉沦海群系放进主世界，并自带密度调节。
 *
 * <p>为什么不用"替换原版沙漠"：整合包里沙漠可能被别的模组整个换成自己的群系，
 * 替换会落空。这里直接声明自己的气候切片，<b>不依赖任何原版群系是否存在</b>。</p>
 *
 * <p>密度怎么调：{@code SLICE_*} 这几个 {@link Climate.Parameter} 区间就是"份额旋钮"——
 * 把区间收窄，群系就变少；放宽就变多。当前目标 ≈ 主世界的 3~5%。</p>
 *
 * <p>为什么用 {@link VanillaParameterOverlayBuilder} 而不是只 {@code addBiome}：
 * 它会把我们的切片<b>叠加</b>在原版参数表上（其余气候仍归原版群系），
 * 避免"区域格子内没有对应条目 → 全部兜底成我们的群系"（曾经导致 45% 覆盖）。</p>
 */
public class SinkSeaRegion extends Region {
    /** 温度：热（原版沙漠所在的高温带）。 */
    private static final Climate.Parameter SLICE_TEMPERATURE = Climate.Parameter.span(0.35F, 1.0F);
    /** 湿度：干旱。 */
    private static final Climate.Parameter SLICE_HUMIDITY = Climate.Parameter.span(-1.0F, 0.0F);
    /** 大陆性：内陆。 */
    private static final Climate.Parameter SLICE_CONTINENTALNESS = Climate.Parameter.span(0.2F, 0.6F);
    /** 侵蚀：低（台地/沙丘）。 */
    private static final Climate.Parameter SLICE_EROSION = Climate.Parameter.span(-1.0F, 0.0F);
    /** 深度：地表。 */
    private static final Climate.Parameter SLICE_DEPTH = Climate.Parameter.point(0.0F);
    /** 怪异度：全范围。 */
    private static final Climate.Parameter SLICE_WEIRDNESS = Climate.Parameter.span(-1.0F, 1.0F);

    public SinkSeaRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, net.minecraft.resources.ResourceKey<Biome>>> mapper) {
        if (!com.sinksea.SinkSeaConfig.enableBiome()) {
            return;
        }
        double scale = com.sinksea.SinkSeaConfig.sliceScale();
        VanillaParameterOverlayBuilder overlay = new VanillaParameterOverlayBuilder();
        overlay.add(Climate.parameters(
                scaled(SLICE_TEMPERATURE, scale),
                scaled(SLICE_HUMIDITY, scale),
                scaled(SLICE_CONTINENTALNESS, scale),
                scaled(SLICE_EROSION, scale),
                SLICE_DEPTH,
                SLICE_WEIRDNESS,
                0.0F), SinkSeaBiomes.SINK_SEA);
        overlay.build().forEach(mapper);
    }

    /** 以区间中心为基准缩放宽度：1.0 = 原样，0.5 变窄、2.0 变宽。 */
    private static Climate.Parameter scaled(Climate.Parameter p, double scale) {
        if (scale == 1.0D) {
            return p;
        }
        float min = p.min();
        float max = p.max();
        float center = (min + max) * 0.5F;
        float half = (max - min) * 0.5F * (float) scale;
        float lo = Math.max(-1.0F, center - half);
        float hi = Math.min(1.0F, center + half);
        return Climate.Parameter.span(lo, hi);
    }
}
