package com.sinksea.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 流光刃：一击标记、下一击爆发。
 *
 * <p>标记与增伤都在 {@link com.sinksea.world.GlowfinBladeBonus} 的同一次伤害结算中处理，
 * 保证「标记 → 消耗」严格交替。</p>
 */
public class GlowfinBladeItem extends SwordItem {
    /** 标记有效期（tick，2 秒）。 */
    public static final int MARK_TICKS = 40;

    public GlowfinBladeItem(Properties properties) {
        super(Tiers.IRON, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.sink_sea.glowfin_blade").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.sink_sea.glowfin_blade.detail")
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}
