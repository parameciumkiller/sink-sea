package com.sinksea.compat;

import com.sinksea.SinkSea;
import com.sinksea.world.SinkSeaBiomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

/**
 * TerraBlender 接入（只在装了 TerraBlender 时加载本类）。
 *
 * <p>两件事：</p>
 * <ol>
 *   <li>注册 {@link SinkSeaRegion}——让沉沦海群系成为主世界的真实群系区；</li>
 *   <li>给它设置地表规则：表层沙子、下面砂岩，看起来就是一片沙漠，
 *       底下再被我们的特征挖成海。</li>
 * </ol>
 */
public final class SinkSeaTerraBlender {
    private static final SurfaceRules.RuleSource SAND = SurfaceRules.state(Blocks.SAND.defaultBlockState());
    private static final SurfaceRules.RuleSource SANDSTONE = SurfaceRules.state(Blocks.SANDSTONE.defaultBlockState());

    private SinkSeaTerraBlender() {
    }

    public static void init() {
        Regions.register(new SinkSeaRegion(SinkSea.id("overworld"), 8));
        SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, SinkSea.MOD_ID, makeRules());
        SinkSea.LOGGER.info("[sink_sea] 已通过 TerraBlender 注册主世界区域（沉沦海群系）");
    }

    private static SurfaceRules.RuleSource makeRules() {
        SurfaceRules.RuleSource desertLike = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(SinkSeaBiomes.SINK_SEA),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SAND),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SANDSTONE)));
        return desertLike;
    }
}
