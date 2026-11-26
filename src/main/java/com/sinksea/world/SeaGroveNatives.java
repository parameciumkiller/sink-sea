package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 水森林洞室的"原住民鱼"。
 *
 * <p>洞穴生成时**只登记两个点**：</p>
 * <ul>
 *   <li><b>洞口</b>：玩家游到 14 格内才触发；</li>
 *   <li><b>洞穴深处</b>：鱼真正刷在这里（约 60% 洞深）。</li>
 * </ul>
 *
 * <p>做法是**先找到一个合法水点，再一次在它周围撒 2–3 条**（而不是"每条鱼各自去找位置"，
 * 那样窄洞里经常只成功一只）。刷出的鱼设成持久化，不会被距离刷掉。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SeaGroveNatives {
    private record Pending(BlockPos mouth, BlockPos deep) {
    }

    private static final Map<Pending, Integer> PENDING = new ConcurrentHashMap<>();
    private static final int MAX_PENDING = 4096;
    private static final double TRIGGER_RADIUS = 14.0D;
    /** 最多补几轮（每轮 20 tick）。 */
    private static final int MAX_TRIES = 4;

    private SeaGroveNatives() {
    }

    /** 世界生成时登记一个洞穴（线程安全）。 */
    public static void register(BlockPos mouth, BlockPos deep) {
        if (PENDING.size() >= MAX_PENDING) {
            return;
        }
        PENDING.put(new Pending(mouth.immutable(), deep.immutable()), 0);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty() || event.getServer().getTickCount() % 20 != 0) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.players().isEmpty()) {
                continue;
            }
            Iterator<Map.Entry<Pending, Integer>> it = PENDING.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Pending, Integer> entry = it.next();
                Pending pending = entry.getKey();
                BlockPos mouth = pending.mouth();
                if (level.getNearestPlayer(mouth.getX(), mouth.getY(), mouth.getZ(), TRIGGER_RADIUS, false) == null) {
                    continue;
                }
                if (spawnGroup(level, pending.deep())) {
                    it.remove();
                } else {
                    int tries = entry.getValue() + 1;
                    if (tries >= MAX_TRIES) {
                        it.remove();
                    } else {
                        entry.setValue(tries);
                    }
                }
            }
        }
    }

    /**
     * 在洞穴深处找一个合法水点，然后**一次刷 2–3 条**在它周围。
     *
     * @return 是否成功刷出至少一条
     */
    private static boolean spawnGroup(ServerLevel level, BlockPos deep) {
        RandomSource random = level.random;
        BlockPos base = null;
        // 先找落点：前 120 次在深处 ±3，之后放宽到 ±8
        for (int attempt = 0; attempt < 200 && base == null; attempt++) {
            int spread = attempt < 120 ? 3 : 8;
            BlockPos pos = deep.offset(random.nextInt(spread * 2 + 1) - spread,
                    random.nextInt(7) - 3,
                    random.nextInt(spread * 2 + 1) - spread);
            if (level.getBlockState(pos).is(Blocks.WATER)
                    && level.getBlockState(pos.above()).is(Blocks.WATER)) {
                base = pos;
            }
        }
        if (base == null) {
            return false; // 深处这一带没有水（被封堵/形状太窄），下一轮再试
        }

        int count = 2 + random.nextInt(2); // 2 或 3
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            // 以 base 为中心撒开，第一个就放在 base 上
            BlockPos pos = i == 0 ? base : base.offset(random.nextInt(5) - 2, random.nextInt(3) - 1,
                    random.nextInt(5) - 2);
            if (!level.getBlockState(pos).is(Blocks.WATER)
                    || !level.getBlockState(pos.above()).is(Blocks.WATER)) {
                pos = base; // 撒出去的位置不合法就回到 base，保证数量
            }
            var created = ModEntities.SINK_FISH.get().spawn(level, pos, MobSpawnType.STRUCTURE);
            if (created instanceof Mob mob) {
                mob.setPersistenceRequired(); // 原住民：不会被距离刷掉
                spawned++;
            }
        }
        return spawned > 0;
    }
}
