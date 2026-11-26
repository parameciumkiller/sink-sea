package com.sinksea.registry;

import com.sinksea.SinkSea;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 鱼鳍盔甲材质（皮革级护甲值，轻便）。 */
public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, SinkSea.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LUMEN = register("lumen",
            Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3,
                    ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 1),
            ModItems.LUMEN_MEMBRANE);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FIN = register("fin",
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 6,
                    ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2),
            ModItems.SINK_FISH_FIN);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name,
                                                                        Map<ArmorItem.Type, Integer> defense,
                                                                        net.neoforged.neoforge.registries.DeferredItem<?> repair) {
        return ARMOR_MATERIALS.register(name, () -> {
            Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
            map.putAll(defense);
            map.put(ArmorItem.Type.BODY, defense.getOrDefault(ArmorItem.Type.CHESTPLATE, 3));
            return new ArmorMaterial(
                    map,
                    10,
                    Holder.direct(SoundEvents.ARMOR_EQUIP_LEATHER.value()),
                    () -> Ingredient.of(repair.get()),
                    List.of(new ArmorMaterial.Layer(SinkSea.id(name))),
                    0.0F,
                    0.0F);
        });
    }

    private ModArmorMaterials() {
    }
}
