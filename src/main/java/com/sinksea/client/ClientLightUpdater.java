package com.sinksea.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 动态光的**重绘驱动**（主线程）。
 *
 * <p>区块网格是缓存好的：光变了但网格不重建就看不到效果。玩家跨过一个方块或换手时，
 * 把周围若干区块段标脏，让它们重新取光重绘。</p>
 */
@EventBusSubscriber(modid = com.sinksea.SinkSea.MOD_ID, value = Dist.CLIENT)
public final class ClientLightUpdater {
    private static final int SECTION_RADIUS = 1;
    private static BlockPos lastPos = null;
    private static boolean lastHolding = false;

    private ClientLightUpdater() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        // 每 tick 在主线程刷新灯源缓存（渲染线程只读）
        DynamicLights.refresh(mc);

        // 限流：每 4 tick 最多重建一次，且用 2 格量化坐标比较
        if (mc.player.tickCount % 4 != 0) {
            return;
        }
        boolean holding = DynamicLights.hasSource();
        BlockPos now = new BlockPos(mc.player.getBlockX() & ~1, mc.player.getBlockY(),
                mc.player.getBlockZ() & ~1);
        if (!holding && !lastHolding) {
            return;
        }
        if (now.equals(lastPos) && holding == lastHolding) {
            return;
        }
        lastPos = now;
        lastHolding = holding;

        int sx = SectionPos.blockToSectionCoord(now.getX());
        int sy = SectionPos.blockToSectionCoord(now.getY());
        int sz = SectionPos.blockToSectionCoord(now.getZ());
        for (int dx = -SECTION_RADIUS; dx <= SECTION_RADIUS; dx++) {
            for (int dy = -SECTION_RADIUS; dy <= SECTION_RADIUS; dy++) {
                for (int dz = -SECTION_RADIUS; dz <= SECTION_RADIUS; dz++) {
                    mc.levelRenderer.setSectionDirtyWithNeighbors(sx + dx, sy + dy, sz + dz);
                }
            }
        }
    }
}
