package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

/**
 * 沉沦海的生物生成控制器。
 *
 * <p>不放生物群系生成表（原版按"每区块上限"批量刷，会在几百区块的大水体里刷出成百上千只），
 * 改成**受控生成**：每 60 tick、每个在沉沦海里的玩家附近，按权重挑一种生物、按"附近同类上限"
 * 决定还能不能刷、再成组刷出。这样玩家视野里始终只有几只，也保证了生态层次：</p>
 *
 * <ul>
 *   <li>灯眼鱼（弱光）—— 成群的 4~8 条</li>
 *   <li>发光鱿鱼（中光）—— 1~2 只</li>
 *   <li>月华水母（中光）—— 1~2 只</li>
 *   <li>深渊守卫（强光）—— 稀有，单只</li>
 * </ul>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SinkSeaSpawns {
    private static final double NEARBY_RADIUS = 96.0D;
    /** 沉沦鲨被击杀后多久不刷新（tick，30 秒）。自然消失不计入。 */
    private static final long SHARK_RESPAWN_DELAY = 600L;
    /** 鲨鱼下次可刷新的世界时间。 */
    private static long sharkUnlockTime = 0L;

    /** 记录一次鲨鱼被击杀，开始冷却。 */
    public static void onSharkKilled(net.minecraft.server.level.ServerLevel level) {
        sharkUnlockTime = level.getGameTime() + SHARK_RESPAWN_DELAY;
    }
    /** 超过这个距离的本模组生物会被清掉（避免堆积）。 */
    private static final double CULL_RADIUS = 80.0D;

    /** 一条生成规则：生物类型、附近上限、单次最少/最多数量、抽中权重、是否必须贴地生成。 */
    private record Rule(java.util.function.Supplier<EntityType<?>> type, int cap, int minGroup, int maxGroup,
                        int weight, boolean onFloor, int minDepthBelowSurface, int maxHeightAboveFloor) {
    }

    // 用 Supplier 延迟取值：静态初始化时 DeferredHolder 还没绑定，直接 .get() 会崩
    private static final List<Rule> RULES = List.of(
            new Rule(() -> ModEntities.SINK_FISH.get(), 12, 4, 8, 6, false, 0, 0),
            new Rule(() -> EntityType.GLOW_SQUID, 6, 1, 2, 3, false, 0, 0),
            new Rule(() -> ModEntities.GLOW_JELLY.get(), 4, 1, 2, 2, false, 0, 0),
            new Rule(() -> ModEntities.LUMEN_JELLY.get(), 3, 1, 3, 3, false, 0, 0),
            // 蛤蜊贴在海床上：必须下方有实心方块才生成，不会从空中掉下来
            new Rule(() -> ModEntities.CLAM.get(), 4, 1, 3, 3, false, 0, 0),
            new Rule(() -> ModEntities.ABYSS_LURKER.get(), 1, 1, 1, 1, false, 0, 0),
            // 渊翼鳐：中层的大型滑翔者（cap 2，权重 2）
            new Rule(() -> ModEntities.ABYSS_RAY.get(), 2, 1, 1, 2, false, 0, 0),
            // 灯眼鮟鱇：海床精英，数量少但权重不低（更容易遇到）
            new Rule(() -> ModEntities.LAMP_ANGLER.get(), 6, 3, 3, 6, false, 12, 10),
            // 沉沦鲨：单体出现的顶级掠食者，周围最多一只
            new Rule(() -> ModEntities.SHARK.get(), 1, 1, 1, 12, false, 6, 10)
    );

    private static final int TOTAL_WEIGHT = RULES.stream().mapToInt(Rule::weight).sum();

    private SinkSeaSpawns() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % 40 != 0) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                // 不在这里用"玩家所在群系"做门槛：玩家可能正漂在海面/空腔里，
                // 群系判断交给目标点（findWaterPos 里会检查 pos 的群系）
                if (!nearSinkSea(level, player)) {
                    continue;
                }
                // 每次触发尝试挑两种生物，避免海面太空
                trySpawn(level, player);
                trySpawn(level, player);
                cullFarMobs(level, player);
            }
        }
    }

    /** 玩家附近有没有沉沦海的水（站水里，或脚下 6 格内有水都算）。 */
    private static boolean nearSinkSea(ServerLevel level, ServerPlayer player) {
        BlockPos p = player.blockPosition();
        if (level.getBlockState(p).is(Blocks.WATER)) {
            return true;
        }
        for (int dy = 1; dy <= 6; dy++) {
            if (level.getBlockState(p.below(dy)).is(Blocks.WATER)) {
                return true;
            }
        }
        return false;
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        // 按权重挑一种生物
        Rule rule = null;
        int roll = random.nextInt(TOTAL_WEIGHT);
        for (Rule candidate : RULES) {
            roll -= candidate.weight();
            if (roll < 0) {
                rule = candidate;
                break;
            }
        }
        if (rule == null) {
            return;
        }
        // 附近同类数量上限
        EntityType<?> type = rule.type().get();
        int nearby = level.getEntitiesOfClass(Entity.class,
                player.getBoundingBox().inflate(NEARBY_RADIUS),
                entity -> entity.getType() == type).size();
        if (nearby >= rule.cap()) {
            return;
        }
        // 鲨鱼：被击杀后的冷却期内不刷新
        if (type == ModEntities.SHARK.get() && level.getGameTime() < sharkUnlockTime) {
            return;
        }

        // 成组生成：找一个水面下的落点，再以它为圆心撒一小群
        BlockPos base = findWaterPos(level, player, random, rule.onFloor(), rule.minDepthBelowSurface(),
                    rule.maxHeightAboveFloor());
        if (base == null) {
            return;
        }
        int count = rule.minGroup() + random.nextInt(Math.max(1, rule.maxGroup() - rule.minGroup() + 1));
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            BlockPos pos = base.offset(random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3);
            if (!isSpawnableWater(level, pos)) {
                continue;
            }
            if (rule.onFloor() && !level.getBlockState(pos.below()).blocksMotion()) {
                continue; // 群内其余个体也要贴地
            }
            Entity entity = type.spawn(level, pos, MobSpawnType.NATURAL);
            if (entity instanceof Mob mob) {
                // 蛤蜊：空中生成 + 高等级急坠，快速落到海床（玩家看到之前就已经沉底了）
                if (mob instanceof com.sinksea.entity.Clam) {
                    mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            com.sinksea.registry.ModEffects.PLUMMET, 140, 3, false, false, false));
                    mob.setDeltaMovement(0.0D, -1.2D, 0.0D);
                }
                // 不设持久化：让原版的"离玩家太远就消失"照常生效，避免水里越游越多
                spawned++;
            }

            if (nearby + spawned >= rule.cap()) {
                break;
            }
        }

    }

    /**
     * 超距清理：把离玩家超过 {@link #CULL_RADIUS} 格的本模组生物清掉。
     * 原版靠"128 格自动消失"，但水生的被动生物有时不会走那条逻辑，
     * 这里加一道保险，避免玩家游过的地方越积越多。
     */
    private static void cullFarMobs(ServerLevel level, ServerPlayer player) {
        double limit = CULL_RADIUS * CULL_RADIUS;
        java.util.List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(CULL_RADIUS + 8.0D),
                mob -> isSinkCreature(mob.getType()));
        for (Mob mob : mobs) {
            if (mob.distanceToSqr(player) > limit) {
                mob.discard();
            }
        }
    }

    private static boolean isSinkCreature(EntityType<?> type) {
        return type == ModEntities.SINK_FISH.get()
                || type == ModEntities.GLOW_JELLY.get()
                || type == ModEntities.LUMEN_JELLY.get()
                || type == ModEntities.CLAM.get()
                || type == ModEntities.ABYSS_LURKER.get()
                || type == ModEntities.ABYSS_RAY.get();
    }

    /** 前方刷怪权重（0.70 = 七成刷在前进方向的前方远处，三成刷在背后）。 */
    private static final float FRONT_CHANCE = 0.70F;
    /** 前方刷怪的最近距离：要远到"从雾里慢慢浮现"，不能在视野里凭空出现。 */
    private static final double FRONT_MIN_DIST = 40.0D;
    private static final double FRONT_MAX_DIST = 60.0D;
    private static final double BACK_MIN_DIST = 20.0D;
    private static final double BACK_MAX_DIST = 40.0D;

    private static BlockPos findWaterPos(ServerLevel level, ServerPlayer player, RandomSource random,
                                         boolean onFloor, int minDepthBelowSurface, int maxHeightAboveFloor) {
        var look = player.getLookAngle();
        // 大部分玩家是一直往前游的，所以七成刷在"正前方很远处"，三成刷在背后
        boolean front = random.nextFloat() < FRONT_CHANCE;
        // 贴底规则：随机点大多悬在半空，少试几次就够，避免大量无效扫描
        int attempts = (maxHeightAboveFloor > 0 || onFloor) ? 28 : 60;
        for (int attempt = 0; attempt < attempts; attempt++) {
            int x = player.getBlockX() + random.nextInt(121) - 60;
            int z = player.getBlockZ() + random.nextInt(121) - 60;
            int y = player.getBlockY() + random.nextInt(29) - 10;
            BlockPos pos = new BlockPos(x, y, z);
            double dx = x + 0.5D - player.getX();
            double dy = y + 0.5D - player.getY();
            double dz = z + 0.5D - player.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double dot = (dx * look.x + dy * look.y + dz * look.z) / Math.max(1.0E-4D, dist);
            if (front) {
                // 前方：40 格开外才会刷，最远 60 格
                if (dist < FRONT_MIN_DIST || dist > FRONT_MAX_DIST || dot < 0.2D) {
                    continue;
                }
            } else {
                // 背后：16–36 格，且不能在视野里
                if (dist < BACK_MIN_DIST || dist > BACK_MAX_DIST || dot > 0.15D) {
                    continue;
                }
            }
            if (!isSpawnableWater(level, pos)) {
                continue;
            }
            if (onFloor) {
                // 贴地生物：直接把 y 拉到海床上方 1~2 格，而不是随机高度
                int floorY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,
                        pos.getX(), pos.getZ());
                pos = new BlockPos(pos.getX(), floorY + random.nextInt(2), pos.getZ());
                if (!isSpawnableWater(level, pos) || !level.getBlockState(pos.below()).blocksMotion()) {
                    continue;
                }
            }
            if (minDepthBelowSurface > 0
                    && pos.getY() > SinkSeaShape.SEA_LEVEL - minDepthBelowSurface) {
                continue; // 不愿靠近水面
            }
            if (maxHeightAboveFloor > 0) {
                // 沉沦海是地下水体，OCEAN_FLOOR 高度图给的是世界地表，不能用。
                // 直接向下扫描，找"真正的海床"：距离不超过 maxHeightAboveFloor 格才算贴底。
                boolean foundFloorCheck = false;
                if (level.getBlockState(pos.below()).blocksMotion()) {
                    foundFloorCheck = true;
                }
                BlockPos probe = pos.below();
                int drop = 1;
                boolean foundFloor = foundFloorCheck;
                while (!foundFloor && drop <= maxHeightAboveFloor) {
                    var st = level.getBlockState(probe);
                    if (st.blocksMotion()) {
                        foundFloor = true;
                        break;
                    }
                    if (!st.is(net.minecraft.world.level.block.Blocks.WATER) && !st.isAir()) {
                        break; // 遇到别的东西（岩浆/其他流体等）就算了
                    }
                    probe = probe.below();
                    drop++;
                }
                if (!foundFloor) {
                    continue;
                }
            }
            if (!level.getBiome(pos).is(SinkSeaBiomes.SINK_SEA)) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private static boolean isSpawnableWater(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }
}
