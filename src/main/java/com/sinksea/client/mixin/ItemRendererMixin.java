package com.sinksea.client.mixin;

import com.sinksea.registry.ModItems;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 魟刺矛：手持时借用**原版三叉戟的 {@code trident_in_hand} 模型**。
 *
 * <p>该模型是 {@code builtin/entity}，其 {@code isCustomRenderer()} 为 true，
 * 于是 {@code ItemRenderer} 会调用 {@code IClientItemExtensions.of(stack).getCustomRenderer()}
 * —— 也就是我们自己的 {@link com.sinksea.client.RaySpearRenderer}，用我们自己的贴图渲染。
 * 物品栏/展示框/掉落物继续用普通 2D 贴图模型。</p>
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"), argsOnly = true, index = 8)
    private BakedModel sinksea$handModel(BakedModel original, ItemStack stack, ItemDisplayContext context) {
        if (!stack.is(ModItems.RAY_SPEAR.get())) {
            return original;
        }
        boolean hand = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if (!hand) {
            return original;
        }
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc.getItemRenderer().getItemModelShaper().getModelManager()
                .getModel(ItemRenderer.TRIDENT_IN_HAND_MODEL);
    }
}
