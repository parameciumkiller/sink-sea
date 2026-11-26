package com.sinksea.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 潮汐护符：带在身上（背包任意位置）时，只要人在水里就会持续获得
 * **水下呼吸 + 海豚的恩惠**，让人能在沉沦海里自由长时间探索。
 */
public class TidalCharmItem extends Item {
    public TidalCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.sink_sea.tidal_charm.desc").withStyle(ChatFormatting.AQUA));
    }

    /** 背包里是否有潮汐护符。 */
    public static boolean isCarried(net.minecraft.world.entity.player.Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof TidalCharmItem) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.getItem() instanceof TidalCharmItem) {
                return true;
            }
        }
        return false;
    }
}
