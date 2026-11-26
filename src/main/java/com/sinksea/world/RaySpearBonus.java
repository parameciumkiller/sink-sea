package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModItems;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 魟刺矛：对水下生物伤害 ×1.5，攻击者在水里再额外 +2。
 *
 * <p>近战与**投掷命中**都生效：投掷时主手已经空了，所以额外检查伤害来源是
 * 挂着本模组矛的 {@link ThrownTrident}。</p>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class RaySpearBonus {
    private static final float AQUATIC_MULTIPLIER = 1.5F;
    private static final float IN_WATER_FLAT = 2.0F;

    private RaySpearBonus() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        Player player = resolveThrower(event);
        if (player == null) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player) {
            return;
        }
        if (!isHoldingOrThrownSpear(event, player)) {
            return;
        }
        MobCategory category = target.getType().getCategory();
        boolean aquatic = target.getType().is(EntityTypeTags.AQUATIC)
                || category == MobCategory.WATER_CREATURE
                || category == MobCategory.WATER_AMBIENT;
        if (!aquatic) {
            return;
        }
        float damage = event.getNewDamage() * AQUATIC_MULTIPLIER;
        if (player.isInWater()) {
            damage += IN_WATER_FLAT;
        }
        event.setNewDamage(damage);
    }

    private static Player resolveThrower(LivingDamageEvent.Pre event) {
        if (event.getSource().getEntity() instanceof Player player) {
            return player;
        }
        return null;
    }

    private static boolean isHoldingOrThrownSpear(LivingDamageEvent.Pre event, Player player) {
        // 近战：主手就是矛
        if (player.getMainHandItem().is(ModItems.RAY_SPEAR.get())) {
            return true;
        }
        // 投掷：伤害来源是挂着本模组矛的三叉戟
        if (event.getSource().getDirectEntity() instanceof ThrownTrident thrown) {
            ItemStack weapon = thrown.getPickupItemStackOrigin();
            return weapon.is(ModItems.RAY_SPEAR.get());
        }
        return false;
    }
}
