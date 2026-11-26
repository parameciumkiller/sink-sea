package com.sinksea.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sinksea.registry.ModComponents;
import com.sinksea.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 鲨鳞锻造配方：**任意盔甲 + 2 个鲨鱼鳞 → 同一件盔甲获得"鲨鳞"标记**。
 *
 * <p>穿齐四件带标记的盔甲即触发全套效果（水下呼吸 / 氧气护盾）。</p>
 */
public record SharkArmorRecipe(Ingredient template, Ingredient base, Ingredient addition) implements SmithingRecipe {

    public static final MapCodec<SharkArmorRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("template").forGetter(SharkArmorRecipe::template),
            Ingredient.CODEC.fieldOf("base").forGetter(SharkArmorRecipe::base),
            Ingredient.CODEC.fieldOf("addition").forGetter(SharkArmorRecipe::addition)
    ).apply(instance, SharkArmorRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SharkArmorRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, SharkArmorRecipe::template,
                    Ingredient.CONTENTS_STREAM_CODEC, SharkArmorRecipe::base,
                    Ingredient.CONTENTS_STREAM_CODEC, SharkArmorRecipe::addition,
                    SharkArmorRecipe::new);

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack baseStack = input.base();
        if (!template.test(input.template()) || !addition.test(input.addition())) {
            return false;
        }
        if (!base.test(baseStack)) {
            return false;
        }
        // 已附过的盔甲不能重复锻造
        return !baseStack.has(ModComponents.SHARK_ARMOR.get());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.base().copy();
        result.setCount(1);
        result.set(ModComponents.SHARK_ARMOR.get(), Boolean.TRUE);
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return new ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE);
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SHARK_ARMOR_SERIALIZER.get();
    }
}
