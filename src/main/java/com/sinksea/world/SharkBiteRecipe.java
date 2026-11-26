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
 * 鲨齿锻造配方：**任意剑 + 2 个鲨鱼牙 → 同一把剑附上鲨齿**。
 *
 * <p>相比固定产出物品的 JSON 配方，这里有两点关键：</p>
 * <ul>
 *   <li>基材用标签判断（{@code #minecraft:swords}），产出**保留原剑**的耐久/附魔/名字；</li>
 *   <li>{@code matches} 里排除"已经带鲨齿"的剑，杜绝无限重复锻造。</li>
 * </ul>
 */
public record SharkBiteRecipe(Ingredient template, Ingredient base, Ingredient addition) implements SmithingRecipe {

    public static final MapCodec<SharkBiteRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("template").forGetter(SharkBiteRecipe::template),
            Ingredient.CODEC.fieldOf("base").forGetter(SharkBiteRecipe::base),
            Ingredient.CODEC.fieldOf("addition").forGetter(SharkBiteRecipe::addition)
    ).apply(instance, SharkBiteRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SharkBiteRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, SharkBiteRecipe::template,
                    Ingredient.CONTENTS_STREAM_CODEC, SharkBiteRecipe::base,
                    Ingredient.CONTENTS_STREAM_CODEC, SharkBiteRecipe::addition,
                    SharkBiteRecipe::new);

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack baseStack = input.base();
        if (!template.test(input.template()) || !addition.test(input.addition())) {
            return false;
        }
        if (!base.test(baseStack)) {
            return false;
        }
        // 已经附过鲨齿的剑不允许再锻造（修无限重复锻造）
        return !baseStack.has(ModComponents.SHARK_BITE.get());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.base().copy();
        result.setCount(1);
        result.set(ModComponents.SHARK_BITE.get(), Boolean.TRUE);
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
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
        return ModRecipes.SHARK_BITE_SERIALIZER.get();
    }
}
