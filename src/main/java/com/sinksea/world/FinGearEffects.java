package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.item.FinBoosterItem;
import com.sinksea.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 鱼鳍装备的水中效果（功能不重复）：
 * <ul>
 *   <li><b>鱼鳍助推器</b>：水中「海豚的恩惠」——机动性；</li>
 *   <li><b>鱼鳍盔甲四件套</b>：水中 <b>护甲 +8、攻击力 +2</b>（战斗向）。</li>
 * </ul>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class FinGearEffects {
    private static final net.minecraft.resources.ResourceLocation ARMOR_ID = SinkSea.id("fin_armor_power");
    private static final net.minecraft.resources.ResourceLocation DAMAGE_ID = SinkSea.id("fin_armor_damage");

    private FinGearEffects() {
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        boolean inWater = player.isInWater();

        // ① 助推器：海豚的恩惠
        if (inWater && FinBoosterItem.isCarried(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, false, false, false));
        }

        // ② 四件套：水中护甲 +8、攻击 +2
        boolean active = inWater && wearsFullFinSet(player);
        apply(player.getAttribute(Attributes.ARMOR), ARMOR_ID, active, 8.0D);
        apply(player.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_ID, active, 2.0D);
    }

    private static void apply(AttributeInstance attribute, net.minecraft.resources.ResourceLocation id,
                             boolean active, double amount) {
        if (attribute == null) {
            return;
        }
        boolean has = attribute.getModifier(id) != null;
        if (active && !has) {
            attribute.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        } else if (!active && has) {
            attribute.removeModifier(id);
        }
    }

    static boolean wearsFullFinSet(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.FIN_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FIN_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.FIN_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.FIN_BOOTS.get());
    }
}
