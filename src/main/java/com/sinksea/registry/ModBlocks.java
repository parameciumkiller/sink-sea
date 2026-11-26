package com.sinksea.registry;

import com.sinksea.SinkSea;
import com.sinksea.block.AttachedWaterloggedBlock;
import com.sinksea.block.SeaPrismBlock;
import com.sinksea.block.WaterloggedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SinkSea.MOD_ID);

    /** 沉海岩：沉沦海空腔的岩壁与海床礁石（只有极弱的微光）。 */
    /** 流光灯：高亮暖光方块。 */
    public static final DeferredBlock<Block> GLOW_LAMP = BLOCKS.registerBlock("glow_lamp", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(0.4F)
                    .lightLevel(state -> 15)
                    .sound(SoundType.GLASS));

    public static final DeferredBlock<Block> SINKSTONE = BLOCKS.registerBlock("sinkstone", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F, 9.0F)
                    .lightLevel(state -> 1)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    /** 海砂：海床的细沙（微光 2）。 */
    public static final DeferredBlock<Block> SINK_SAND = BLOCKS.registerBlock("sink_sand", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.6F)
                    .lightLevel(state -> 2)
                    .sound(SoundType.SAND));

    /** 夜光珊瑚：柔和的生物荧光，亮度 7。 */
    public static final DeferredBlock<Block> SINK_CORAL_BLOCK = BLOCKS.registerBlock("sink_coral_block", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.2F, 6.0F)
                    .lightLevel(state -> 7)
                    .sound(SoundType.CORAL_BLOCK));

    /** 月华晶石：海底主力光源，亮度 12；放在水里会保持满水（含水方块）。 */
    public static final DeferredBlock<Block> GLOW_CRYSTAL_BLOCK = BLOCKS.registerBlock("glow_crystal_block", WaterloggedBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F, 6.0F)
                    .lightLevel(state -> 12)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST));

    /** 月华晶簇：贴壁生长的小晶体，亮度 8；含水，且缺少支撑会自毁（不会悬空）。 */
    public static final DeferredBlock<Block> GLOW_CRYSTAL_CLUSTER = BLOCKS.registerBlock("glow_crystal_cluster", AttachedWaterloggedBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.6F)
                    .lightLevel(state -> 8)
                    .noOcclusion()
                    .sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.DESTROY));

    /** 海羽藻：水草，亮度 6；含水，且缺少支撑会自毁（不会悬空）。 */
    public static final DeferredBlock<Block> SINK_SEA_KELP = BLOCKS.registerBlock("sink_sea_kelp", AttachedWaterloggedBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .strength(0.2F)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> 6)
                    .sound(SoundType.WET_GRASS)
                    .pushReaction(PushReaction.DESTROY));

    /** 深渊岩：晶体洞内壁的深蓝岩石，和外部暖砂石灰形成冷暖对比。 */
    public static final DeferredBlock<Block> ABYSS_STONE = BLOCKS.registerBlock("abyss_stone", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.6F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE));

    /** 棱晶基座：海棱晶生长的基底（晶体洞里内壁上的一圈蓝色晶床），微光 7。 */
    public static final DeferredBlock<Block> PRISM_BED = BLOCKS.registerBlock("prism_bed", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.2F, 6.0F)
                    .lightLevel(state -> 7)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST));

    /** 海棱晶：晶体洞内壁长出的**晶簇**，带朝向（像紫水晶簇），亮度 12；含水，缺支撑自毁。 */
    public static final DeferredBlock<Block> SEA_PRISM = BLOCKS.registerBlock("sea_prism", SeaPrismBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.7F, 4.0F)
                    .lightLevel(state -> 12)
                    .noOcclusion()
                    .noCollission()
                    .sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.DESTROY));

    // ── 失落文明的遗迹方块 ────────────────────────────────────────────────

    /** 沉没石砖：遗迹建筑的墙体（微光 2）。 */
    public static final DeferredBlock<Block> SUNKEN_BRICKS = BLOCKS.registerBlock("sunken_bricks", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.8F, 7.0F)
                    .lightLevel(state -> 2)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    /** 沉没石砖台阶：失落灯塔内部旋转楼梯用。 */
    public static final DeferredBlock<Block> SUNKEN_BRICK_STAIRS = BLOCKS.registerBlock("sunken_brick_stairs",
            props -> new net.minecraft.world.level.block.StairBlock(SUNKEN_BRICKS.get().defaultBlockState(), props),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.8F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    /** 盐壳：退潮后晒出来的白色盐壳，薄、脆，沙漠地表就是靠它盖住旧海的入口。 */
    public static final DeferredBlock<Block> SALT_CRUST = BLOCKS.registerBlock("salt_crust", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.4F)
                    .sound(SoundType.SAND));

    /** 盐块：压实的白色盐层，可作为建材。 */
    public static final DeferredBlock<Block> SALT_BLOCK = BLOCKS.registerBlock("salt_block", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.2F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE));

    /** 流沙：踩上去 1 tick 就整片塌掉的沙色地面，贴在沉沦海入口处伪装成普通沙地。 */
    public static final DeferredBlock<Block> QUICKSAND = BLOCKS.registerBlock("quicksand",
            com.sinksea.block.CollapsingBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.35F)
                    .sound(SoundType.SAND));

    /** 荧光珊瑚虫群：贴在海床/洞壁上的活体发光装饰，会开合（闭 4 / 开 11）。 */
    public static final DeferredBlock<Block> CORAL_POLYPS = BLOCKS.registerBlock("coral_polyps",
            com.sinksea.block.CoralPolypsBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.2F)
                    .sound(SoundType.CORAL_BLOCK)
                    .noCollission()
                    .randomTicks()
                    .lightLevel(state -> state.getValue(com.sinksea.block.CoralPolypsBlock.OPEN) ? 11 : 4));

    /** 板条箱：无界面的储物方块，右键存入、挖掉全爆，木质材质。 */
    public static final DeferredBlock<Block> CRATE = BLOCKS.registerBlock("crate", com.sinksea.block.CrateBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.8F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    /** 断柱：倾倒的石柱段（微光 2）。 */
    public static final DeferredBlock<Block> BROKEN_PILLAR = BLOCKS.registerBlock("broken_pillar", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.6F, 7.0F)
                    .lightLevel(state -> 2)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE));

    /** 锈蚀铜灯：遗迹里还在发亮的铜灯，亮度 12。 */
    public static final DeferredBlock<Block> RUSTED_LAMP = BLOCKS.registerBlock("rusted_lamp", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.2F, 6.0F)
                    .lightLevel(state -> 12)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER));

    /** 贝壳沙：细碎的贝壳沉积（微光 2）。 */
    /** 沉沦巨藻：水森林洞室的主体植物，竖直叠生成整株。 */
    public static final DeferredBlock<Block> GIANT_KELP = BLOCKS.registerBlock("giant_kelp",
            com.sinksea.block.GiantKelpBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> 5)
                    .sound(SoundType.WET_GRASS));

    /** 幽光藤：从洞顶垂下的发光植物。 */
    public static final DeferredBlock<Block> GLOW_VINE = BLOCKS.registerBlock("glow_vine",
            com.sinksea.block.GlowVineBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> 11)
                    .sound(SoundType.WET_GRASS));

    /** 幽光花：长在洞底、会发光的花。 */
    public static final DeferredBlock<Block> GLOW_BLOOM = BLOCKS.registerBlock("glow_bloom",
            com.sinksea.block.GlowBloomBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> 12)
                    .sound(SoundType.WET_GRASS));

    /** 骨白珊瑚块。 */
    public static final DeferredBlock<Block> BLEACHED_CORAL_BLOCK = BLOCKS.registerBlock("bleached_coral_block",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.8F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 0));

    /** 骨白珊瑚。 */
    public static final DeferredBlock<Block> BLEACHED_CORAL_FAN = BLOCKS.registerBlock("bleached_coral_fan",
            com.sinksea.block.AttachedWaterloggedBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.8F)
                    .sound(SoundType.STONE)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> 2));

    /** 风化遗迹砖。 */
    public static final DeferredBlock<Block> WEATHERED_BRICKS = BLOCKS.registerBlock("weathered_bricks",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.8F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 0));

    /** 风蚀岩。 */
    public static final DeferredBlock<Block> ERODED_ROCK = BLOCKS.registerBlock("eroded_rock",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.8F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 0));

    /** 鮟鱇灯笼：放在地上照亮四周。 */
    public static final DeferredBlock<Block> ANGLER_LANTERN = BLOCKS.registerBlock("angler_lantern",
            com.sinksea.block.WaterloggedBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.4F)
                    .lightLevel(state -> 15)
                    .sound(SoundType.GLASS));

    public static final DeferredBlock<Block> SHELL_SAND = BLOCKS.registerBlock("shell_sand", Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .lightLevel(state -> 2)
                    .sound(SoundType.SAND));

    private ModBlocks() {
    }
}
