package com.sinksea.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 鱼鳍助推器：放在背包里，只要在水里就游得更快（海豚的恩惠由 tick 处理器施加）。 */
public class FinBoosterItem extends Item {
    public FinBoosterItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sink_sea.fin_booster").withStyle(ChatFormatting.AQUA));
    }

    /** 背包/副手是否带助推器。 */
    public static boolean isCarried(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof FinBoosterItem) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.getItem() instanceof FinBoosterItem) {
                return true;
            }
        }
        return false;
    }
}
