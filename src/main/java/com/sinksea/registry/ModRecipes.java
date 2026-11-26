package com.sinksea.registry;

import com.sinksea.SinkSea;
import com.sinksea.world.SharkBiteRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 自定义配方。 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SinkSea.MOD_ID);

    @SuppressWarnings("unused")
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SinkSea.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SharkBiteRecipe>> SHARK_BITE_SERIALIZER =
            SERIALIZERS.register("shark_bite", () -> new RecipeSerializer<SharkBiteRecipe>() {
                @Override
                public com.mojang.serialization.MapCodec<SharkBiteRecipe> codec() {
                    return SharkBiteRecipe.CODEC;
                }

                @Override
                public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, SharkBiteRecipe> streamCodec() {
                    return SharkBiteRecipe.STREAM_CODEC;
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<com.sinksea.world.SharkArmorRecipe>> SHARK_ARMOR_SERIALIZER =
            SERIALIZERS.register("shark_armor", () -> new RecipeSerializer<com.sinksea.world.SharkArmorRecipe>() {
                @Override
                public com.mojang.serialization.MapCodec<com.sinksea.world.SharkArmorRecipe> codec() {
                    return com.sinksea.world.SharkArmorRecipe.CODEC;
                }

                @Override
                public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf,
                        com.sinksea.world.SharkArmorRecipe> streamCodec() {
                    return com.sinksea.world.SharkArmorRecipe.STREAM_CODEC;
                }
            });

    private ModRecipes() {
    }
}
