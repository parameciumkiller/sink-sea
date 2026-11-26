package com.sinksea.world;

import com.sinksea.SinkSea;
import com.sinksea.registry.ModItems;
import com.sinksea.registry.ModPotions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/**
 * 酿造台配方（走原版药水体系）：
 * <ul>
 *   <li>粗制的药水 + 辉光胶质 → <b>发光药剂</b></li>
 *   <li>发光药剂 + 红石 → 发光药剂（延长）</li>
 * </ul>
 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SinkSeaBrewing {
    private SinkSeaBrewing() {
    }

    @SubscribeEvent
    public static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();
        // 粗制的药水 + 辉光胶质 → 发光药剂
        builder.addMix(Potions.AWKWARD, ModItems.LUMEN_GEL.get(), ModPotions.GLOW);
        // 发光药剂 + 红石 → 延长版
        builder.addMix(ModPotions.GLOW, Items.REDSTONE, ModPotions.LONG_GLOW);
    }
}
