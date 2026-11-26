package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.world.SinkSeaBiomes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SuspendedParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Queue;

/**
 * 沉沦海里的“黑色悬浮粒子”清洗器。
 *
 * <p>问题：玩家在水下时，游戏会持续生成 {@link SuspendedParticle}（每 tick 几十个）。
 * 这个粒子用 {@code PARTICLE_SHEET_OPAQUE}（不透明）渲染，贴图本身又是暗色，
 * 在沉沦海这种光照为 0 的深水里就渲染成一粒粒纯黑小方块，非常刺眼。</p>
 *
 * <p>做法：玩家处于沉沦海群系时，<b>每帧在粒子渲染之前</b>把这些 SuspendedParticle
 * 从粒子引擎里移除（渲染阶段清理，保证一帧都不会被画出来）。
 * 只影响沉沦海，其它群系（含原版水域）完全不变。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID, value = Dist.CLIENT)
public final class SinkSeaParticleFilter {
    private static Field particlesField;
    private static boolean unavailable;
    private static long removedTotal;

    private SinkSeaParticleFilter() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        purge();
    }

    /** 粒子渲染之前再清一遍，保证这一帧也不会画出来。 */
    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            purge();
        }
    }

    @SuppressWarnings("unchecked")
    private static void purge() {
        if (unavailable || !com.sinksea.SinkSeaConfig.particleCleanse()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.particleEngine == null) {
            return;
        }
        if (!mc.level.getBiome(mc.player.blockPosition()).is(SinkSeaBiomes.SINK_SEA)) {
            return;
        }
        try {
            if (particlesField == null) {
                Field field = ParticleEngine.class.getDeclaredField("particles");
                field.setAccessible(true);
                particlesField = field;
            }
            Map<ParticleRenderType, Queue<Particle>> map =
                    (Map<ParticleRenderType, Queue<Particle>>) particlesField.get(mc.particleEngine);
            if (map == null) {
                return;
            }
            int removed = 0;
            for (Queue<Particle> queue : map.values()) {
                int before = queue.size();
                queue.removeIf(particle -> particle instanceof SuspendedParticle);
                removed += before - queue.size();
            }
            removedTotal += removed;
            if (removedTotal > 0 && removedTotal % 5000 < removed) {
                SinkSea.LOGGER.debug("[sink_sea][particles] 清洗黑色悬浮粒子：本次 {} 个，累计 {} 个", removed, removedTotal);
            }
        } catch (Throwable throwable) {
            unavailable = true;
            SinkSea.LOGGER.warn("[sink_sea][particles] 无法访问粒子表，停止清洗：{}", throwable.toString());
        }
    }
}
