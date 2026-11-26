package com.sinksea.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

/** 魟刺矛：三叉戟变体（手持用我们的 3D 贴图模型，物品栏用我们的 2D 贴图）。 */
public class RaySpearItem extends TridentItem {
    public RaySpearItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.sinksea.client.RaySpearRenderer.get();
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.sink_sea.ray_spear").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.sink_sea.ray_spear.detail")
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}
