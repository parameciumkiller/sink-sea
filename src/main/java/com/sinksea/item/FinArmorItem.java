package com.sinksea.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;

import java.util.List;

/** 鱼鳍盔甲：全套在水下提供护甲与攻击力加成（效果在 FinGearEffects 中施加）。 */
public class FinArmorItem extends ArmorItem {
    public FinArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.sink_sea.fin_armor").withStyle(ChatFormatting.AQUA));
    }
}
