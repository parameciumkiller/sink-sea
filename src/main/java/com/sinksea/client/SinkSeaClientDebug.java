package com.sinksea.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.sinksea.SinkSea;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

/**
 * 客户端诊断：把当前存活的粒子按「类名 + 渲染类型」统计后写到日志里，
 * 用来定位“沉沦海里显示为黑色”的粒子究竟是什么。
 * <p>用法：{@code /sinkseaclient particles}</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SinkSeaClientDebug {
    private SinkSeaClientDebug() {
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("sinkseaclient")
                .then(Commands.literal("particles").executes(ctx -> {
                    dumpParticles();
                    return 1;
                }));
        event.getDispatcher().register(root);
    }

    @SuppressWarnings("unchecked")
    private static void dumpParticles() {
        Minecraft mc = Minecraft.getInstance();
        ParticleEngine engine = mc.particleEngine;
        if (engine == null) {
            SinkSea.LOGGER.info("[sink_sea][particles] 粒子引擎为空");
            return;
        }
        try {
            Field field = ParticleEngine.class.getDeclaredField("particles");
            field.setAccessible(true);
            Map<ParticleRenderType, Queue<Particle>> map = (Map<ParticleRenderType, Queue<Particle>>) field.get(engine);
            Map<String, Integer> counts = new HashMap<>();
            int total = 0;
            for (Map.Entry<ParticleRenderType, Queue<Particle>> entry : map.entrySet()) {
                for (Particle particle : entry.getValue()) {
                    String key = particle.getClass().getSimpleName() + " @ " + entry.getKey();
                    counts.merge(key, 1, Integer::sum);
                    total++;
                }
            }
            SinkSea.LOGGER.info("[sink_sea][particles] 存活粒子总数={}，按类型：", total);
            counts.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .limit(12)
                    .forEach(e -> SinkSea.LOGGER.info("[sink_sea][particles]   {} × {}", e.getValue(), e.getKey()));
        } catch (Throwable throwable) {
            SinkSea.LOGGER.warn("[sink_sea][particles] 读取粒子表失败：{}", throwable.toString());
        }
    }
}
