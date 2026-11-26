package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 鲨鱼鳞全套盔甲：自定义氧气护盾。
 *
 * <p>两种回氧状态，规则完全不同：</p>
 * <table border="1">
 *   <tr><th>状态</th><th>触发</th><th>是否会被打断</th><th>护盾</th><th>窒息伤害</th></tr>
 *   <tr><td><b>清零回氧</b></td><td>氧气被扣光后 1 秒</td><td><b>不会</b>（挨打也继续回）</td><td>关闭，正常受伤</td><td><b>有</b></td></tr>
 *   <tr><td><b>闲置回氧</b></td><td>5 秒未受击</td><td><b>会</b>（挨打即停）</td><td>开启，扣氧气不受伤</td><td><b>无</b></td></tr>
 * </table>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SharkArmorEffects {
    private static final int MAX_AIR = 300;
    /** 每次受伤消耗 4 格氧气（1 格 = 30 tick）。 */
    private static final int OXYGEN_COST = 120;
    private static final int REGEN_PER_TICK = 5;
    /** 清零回氧的启动延迟。 */
    private static final int DEPLETED_DELAY = 20;
    /** 闲置多久开始回氧。 */
    private static final int IDLE_RECOVER = 100;

    private static final Map<UUID, Integer> OXYGEN = new ConcurrentHashMap<>();
    /** 清零回氧状态（不可打断）。 */
    private static final Map<UUID, Boolean> DEPLETED = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> DEPLETED_AT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_HIT = new ConcurrentHashMap<>();

    private SharkArmorEffects() {
    }

    private static boolean fullSet(ServerPlayer player) {
        return isShark(player.getItemBySlot(EquipmentSlot.HEAD))
                && isShark(player.getItemBySlot(EquipmentSlot.CHEST))
                && isShark(player.getItemBySlot(EquipmentSlot.LEGS))
                && isShark(player.getItemBySlot(EquipmentSlot.FEET));
    }

    private static boolean isShark(ItemStack stack) {
        // 任意盔甲只要经过鲨鳞锻造（带 shark_armor 组件）就算数
        return stack.has(com.sinksea.registry.ModComponents.SHARK_ARMOR.get());
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        UUID id = player.getUUID();
        if (!fullSet(player)) {
            OXYGEN.remove(id);
            DEPLETED.remove(id);
            DEPLETED_AT.remove(id);
            LAST_HIT.remove(id);
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 220, 0, true, false, false));

        int now = player.tickCount;
        int oxy = OXYGEN.computeIfAbsent(id, k -> MAX_AIR);

        if (Boolean.TRUE.equals(DEPLETED.get(id))) {
            // ── 清零回氧：不可打断，伴随窒息，护盾关闭 ──
            // 窒息伤害：从清零那一刻就开始，与 1 秒回氧延迟无关
            if (now % 20 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
            }
            if (now - DEPLETED_AT.getOrDefault(id, now) >= DEPLETED_DELAY) {
                oxy = Math.min(MAX_AIR, oxy + REGEN_PER_TICK);
            }
            if (oxy >= MAX_AIR) {
                DEPLETED.put(id, false);
                DEPLETED_AT.remove(id);
            }
        } else if (oxy < MAX_AIR && now - LAST_HIT.getOrDefault(id, now) >= IDLE_RECOVER) {
            // ── 闲置回氧：挨打即停，无窒息，护盾仍然有效 ──
            oxy = Math.min(MAX_AIR, oxy + REGEN_PER_TICK);
        }

        OXYGEN.put(id, oxy);
        player.setAirSupply(oxy); // 禁止原版自然回氧
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!fullSet(player)) {
            return;
        }
        // 环境伤害白名单：不算受击
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.DROWN)
                || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return;
        }

        UUID id = player.getUUID();

        // 清零回氧状态：护盾关闭 → 正常受伤（不消耗、也不打断回氧）
        if (Boolean.TRUE.equals(DEPLETED.get(id))) {
            return;
        }

        LAST_HIT.put(id, player.tickCount); // 打断闲置回氧

        int oxy = OXYGEN.getOrDefault(id, MAX_AIR);
        if (oxy > 0) {
            int left = Math.max(0, oxy - OXYGEN_COST);
            OXYGEN.put(id, left);
            player.setAirSupply(left);
            player.hurtTime = 0;
            event.setNewDamage(0.0F);
            if (left <= 0) {
                DEPLETED.put(id, true);
                DEPLETED_AT.put(id, player.tickCount);
                // 清零当刻立刻受一次窒息伤害
                player.hurt(player.damageSources().drown(), 1.0F);
            }
        }
    }
}
