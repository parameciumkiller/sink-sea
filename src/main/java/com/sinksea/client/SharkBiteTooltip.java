package com.sinksea.client;

import com.sinksea.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** 带"鲨齿"的武器 / 带"鲨鳞"的盔甲：显示效果说明。 */
@EventBusSubscriber(modid = com.sinksea.SinkSea.MOD_ID, value = Dist.CLIENT)
public final class SharkBiteTooltip {
    private SharkBiteTooltip() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();

        if (stack.has(ModComponents.SHARK_BITE.get())) {
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.shark_bite")
                    .withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.shark_bite.detail")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        if (stack.is(com.sinksea.registry.ModItems.ANGLER_LURE.get())) {
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.angler_lure")
                    .withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.angler_lure.detail")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        boolean lumen = stack.is(com.sinksea.registry.ModItems.LUMEN_HELMET.get())
                || stack.is(com.sinksea.registry.ModItems.LUMEN_CHESTPLATE.get())
                || stack.is(com.sinksea.registry.ModItems.LUMEN_LEGGINGS.get())
                || stack.is(com.sinksea.registry.ModItems.LUMEN_BOOTS.get());
        if (lumen) {
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.lumen_armor")
                    .withStyle(ChatFormatting.AQUA));
        }

        if (stack.has(ModComponents.SHARK_ARMOR.get())) {
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.shark_armor")
                    .withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.sink_sea.shark_armor.detail")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
