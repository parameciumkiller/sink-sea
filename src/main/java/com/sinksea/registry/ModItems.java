package com.sinksea.registry;

import com.sinksea.SinkSea;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SinkSea.MOD_ID);

    public static final DeferredItem<BlockItem> SINKSTONE = ITEMS.registerSimpleBlockItem(ModBlocks.SINKSTONE);
    public static final DeferredItem<BlockItem> SINK_SAND = ITEMS.registerSimpleBlockItem(ModBlocks.SINK_SAND);
    public static final DeferredItem<BlockItem> SINK_CORAL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.SINK_CORAL_BLOCK);
    public static final DeferredItem<BlockItem> GLOW_CRYSTAL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.GLOW_CRYSTAL_BLOCK);
    public static final DeferredItem<BlockItem> GLOW_CRYSTAL_CLUSTER = ITEMS.registerSimpleBlockItem(ModBlocks.GLOW_CRYSTAL_CLUSTER);
    public static final DeferredItem<BlockItem> SEA_PRISM = ITEMS.registerSimpleBlockItem(ModBlocks.SEA_PRISM);
    public static final DeferredItem<BlockItem> ABYSS_STONE = ITEMS.registerSimpleBlockItem(ModBlocks.ABYSS_STONE);
    public static final DeferredItem<BlockItem> PRISM_BED = ITEMS.registerSimpleBlockItem(ModBlocks.PRISM_BED);
    public static final DeferredItem<BlockItem> SINK_SEA_KELP = ITEMS.registerSimpleBlockItem(ModBlocks.SINK_SEA_KELP);

    public static final DeferredItem<BlockItem> SUNKEN_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.SUNKEN_BRICKS);
    public static final DeferredItem<BlockItem> BROKEN_PILLAR = ITEMS.registerSimpleBlockItem(ModBlocks.BROKEN_PILLAR);
    public static final DeferredItem<BlockItem> SUNKEN_BRICK_STAIRS = ITEMS.registerSimpleBlockItem(ModBlocks.SUNKEN_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> CRATE = ITEMS.registerSimpleBlockItem(ModBlocks.CRATE);
    public static final DeferredItem<BlockItem> SALT_CRUST = ITEMS.registerSimpleBlockItem(ModBlocks.SALT_CRUST);
    public static final DeferredItem<BlockItem> SALT_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.SALT_BLOCK);
    public static final DeferredItem<BlockItem> QUICKSAND = ITEMS.registerSimpleBlockItem(ModBlocks.QUICKSAND);
    public static final DeferredItem<BlockItem> CORAL_POLYPS = ITEMS.registerSimpleBlockItem(ModBlocks.CORAL_POLYPS);

    /** 潮汐护符：携带时在水中持续获得水下呼吸 + 海豚的恩惠。 */
    public static final DeferredItem<com.sinksea.item.TidalCharmItem> TIDAL_CHARM =
            ITEMS.register("tidal_charm", () -> new com.sinksea.item.TidalCharmItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> RUSTED_LAMP = ITEMS.registerSimpleBlockItem(ModBlocks.RUSTED_LAMP);
    public static final DeferredItem<BlockItem> SHELL_SAND = ITEMS.registerSimpleBlockItem(ModBlocks.SHELL_SAND);
    public static final DeferredItem<BlockItem> ANGLER_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.ANGLER_LANTERN);
    public static final DeferredItem<BlockItem> BLEACHED_CORAL_BLOCK = ITEMS.registerSimpleBlockItem(ModBlocks.BLEACHED_CORAL_BLOCK);
    public static final DeferredItem<BlockItem> BLEACHED_CORAL_FAN = ITEMS.registerSimpleBlockItem(ModBlocks.BLEACHED_CORAL_FAN);
    public static final DeferredItem<BlockItem> WEATHERED_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.WEATHERED_BRICKS);
    public static final DeferredItem<BlockItem> ERODED_ROCK = ITEMS.registerSimpleBlockItem(ModBlocks.ERODED_ROCK);
    public static final DeferredItem<BlockItem> GLOW_BLOOM = ITEMS.registerSimpleBlockItem(ModBlocks.GLOW_BLOOM);
    public static final DeferredItem<BlockItem> GIANT_KELP = ITEMS.registerSimpleBlockItem(ModBlocks.GIANT_KELP);
    public static final DeferredItem<BlockItem> GLOW_VINE = ITEMS.registerSimpleBlockItem(ModBlocks.GLOW_VINE);
    public static final DeferredItem<BlockItem> GLOW_LAMP = ITEMS.registerSimpleBlockItem(ModBlocks.GLOW_LAMP);

    /** 月华碎片：晶簇/晶石的掉落物，用来合成照明方块。 */
    public static final DeferredItem<Item> GLOW_SHARD = ITEMS.registerSimpleItem("glow_shard");

    /** 沉珠：深渊守卫的掉落物。 */
    public static final DeferredItem<Item> SINK_PEARL = ITEMS.registerSimpleItem("sink_pearl");
    public static final DeferredItem<Item> ANGLER_LURE = ITEMS.registerSimpleItem("angler_lure");
    /** 鲨鱼牙：武器锻造材料。 */
    public static final DeferredItem<Item> SHARK_TOOTH = ITEMS.registerSimpleItem("shark_tooth");
    /** 鲨鱼鳞：盔甲锻造材料。 */
    /** 烤蛤蜊肉。 */
    public static final DeferredItem<Item> COOKED_CLAM_MEAT = ITEMS.registerItem("cooked_clam_meat", p -> new Item(p
            .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build())));

    public static final DeferredItem<Item> SHARK_SCALE = ITEMS.registerSimpleItem("shark_scale");
    public static final DeferredItem<Item> SINK_FISH_FIN = ITEMS.registerSimpleItem("sink_fish_fin");
    /** 鱼鳍盔甲：皮革级护甲值，轻便。 */
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> FIN_HELMET =
            ITEMS.registerItem("fin_helmet", p -> new com.sinksea.item.FinArmorItem(
                    ModArmorMaterials.FIN, net.minecraft.world.item.ArmorItem.Type.HELMET, p.durability(165)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> FIN_CHESTPLATE =
            ITEMS.registerItem("fin_chestplate", p -> new com.sinksea.item.FinArmorItem(
                    ModArmorMaterials.FIN, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, p.durability(240)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> FIN_LEGGINGS =
            ITEMS.registerItem("fin_leggings", p -> new com.sinksea.item.FinArmorItem(
                    ModArmorMaterials.FIN, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, p.durability(225)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> FIN_BOOTS =
            ITEMS.registerItem("fin_boots", p -> new com.sinksea.item.FinArmorItem(
                    ModArmorMaterials.FIN, net.minecraft.world.item.ArmorItem.Type.BOOTS, p.durability(195)));

    /** 鱼鳍刀：轻快的单手武器。 */
    public static final DeferredItem<net.minecraft.world.item.SwordItem> FIN_BLADE =
            ITEMS.registerItem("fin_blade", p -> new net.minecraft.world.item.SwordItem(
                    net.minecraft.world.item.Tiers.IRON, p.attributes(net.minecraft.world.item.SwordItem.createAttributes(
                            net.minecraft.world.item.Tiers.IRON, 2, -1.8F))));

    /** 鱼鳍助推器：携带时水中游得更快。 */
    public static final DeferredItem<Item> FIN_BOOSTER =
            ITEMS.register("fin_booster", () -> new com.sinksea.item.FinBoosterItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> GLOWFIN_SCALE = ITEMS.registerSimpleItem("glowfin_scale");
    /** 流光刃：命中标记目标，追击发光目标伤害提升。 */
    public static final DeferredItem<com.sinksea.item.GlowfinBladeItem> GLOWFIN_BLADE =
            ITEMS.registerItem("glowfin_blade", p -> new com.sinksea.item.GlowfinBladeItem(p
                    .durability(320)
                    .attributes(net.minecraft.world.item.SwordItem.createAttributes(
                            net.minecraft.world.item.Tiers.IRON, 3, -1.9F))));

    public static final DeferredItem<Item> LUMEN_MEMBRANE = ITEMS.registerSimpleItem("lumen_membrane");
    /** 流明膜盔甲：皮革强度、自带发光。 */
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> LUMEN_HELMET =
            ITEMS.registerItem("lumen_helmet", p -> new net.minecraft.world.item.ArmorItem(
                    ModArmorMaterials.LUMEN, net.minecraft.world.item.ArmorItem.Type.HELMET, p.durability(55)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> LUMEN_CHESTPLATE =
            ITEMS.registerItem("lumen_chestplate", p -> new net.minecraft.world.item.ArmorItem(
                    ModArmorMaterials.LUMEN, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, p.durability(80)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> LUMEN_LEGGINGS =
            ITEMS.registerItem("lumen_leggings", p -> new net.minecraft.world.item.ArmorItem(
                    ModArmorMaterials.LUMEN, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, p.durability(75)));
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> LUMEN_BOOTS =
            ITEMS.registerItem("lumen_boots", p -> new net.minecraft.world.item.ArmorItem(
                    ModArmorMaterials.LUMEN, net.minecraft.world.item.ArmorItem.Type.BOOTS, p.durability(65)));

    /** 魟刺矛：三叉戟变体，对水下生物增伤。 */
    public static final DeferredItem<com.sinksea.item.RaySpearItem> RAY_SPEAR =
            ITEMS.registerItem("ray_spear", p -> new com.sinksea.item.RaySpearItem(p
                    .durability(320)
                    .attributes(net.minecraft.world.item.TridentItem.createAttributes())));

    /** 辉光胶质：可食用，中毒 10 秒 + 夜视 3 分钟 + 发光。 */
    public static final DeferredItem<Item> LUMEN_GEL = ITEMS.registerItem("lumen_gel", p -> new Item(p
            .food(new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationModifier(0.2F)
                    .effect(() -> new MobEffectInstance(MobEffects.POISON, 200, 0), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.GLOWING, 3600, 0), 1.0F)
                    .alwaysEdible()
                    .build())));
    /** 蛤蜊肉：可生吃，也可烤熟。 */
    public static final DeferredItem<Item> CLAM_MEAT = ITEMS.registerItem("clam_meat", p -> new Item(p
            .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build())));
    public static final DeferredItem<Item> PURPLE_AMBER = ITEMS.registerSimpleItem("purple_amber");
    public static final DeferredItem<Item> RAY_BARB = ITEMS.registerSimpleItem("ray_barb");
    /** 鲨齿锻造模板：灯塔板条箱里有概率开出。 */
    public static final DeferredItem<Item> SHARK_BITE_TEMPLATE =
            ITEMS.registerSimpleItem("shark_bite_template");
    /** 鲨鳞锻造模板：考古可发掘。 */
    public static final DeferredItem<Item> SHARK_SCALE_TEMPLATE =
            ITEMS.registerSimpleItem("shark_scale_template");
    /** 沉沦鱼刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> SINK_FISH_SPAWN_EGG =
            ITEMS.register("sink_fish_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.SINK_FISH.get(), 0x1E4A55, 0x4FA8B4,
                    new net.minecraft.world.item.Item.Properties()));
    /** 幽光水母刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> GLOW_JELLY_SPAWN_EGG =
            ITEMS.register("glow_jelly_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.GLOW_JELLY.get(), 0x14313F, 0x63C9D2,
                    new net.minecraft.world.item.Item.Properties()));
    /** 明光水母刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> LUMEN_JELLY_SPAWN_EGG =
            ITEMS.register("lumen_jelly_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.LUMEN_JELLY.get(), 0x18384A, 0x8FD6E6,
                    new net.minecraft.world.item.Item.Properties()));
    /** 沉沦蛤蜊刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> CLAM_SPAWN_EGG =
            ITEMS.register("clam_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.CLAM.get(), 0x2A4453, 0xB9C9C2,
                    new net.minecraft.world.item.Item.Properties()));
    /** 深渊守卫刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> ABYSS_LURKER_SPAWN_EGG =
            ITEMS.register("abyss_lurker_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.ABYSS_LURKER.get(), 0x1B2B3A, 0x3E6C7E,
                    new net.minecraft.world.item.Item.Properties()));
    /** 渊翼鳐刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> ABYSS_RAY_SPAWN_EGG =
            ITEMS.register("abyss_ray_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.ABYSS_RAY.get(), 0x16273A, 0x5A8FA8,
                    new net.minecraft.world.item.Item.Properties()));
    /** 灯眼鮟鱇刷怪蛋。 */
    /** 沉沦鲨刷怪蛋。 */
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> SHARK_SPAWN_EGG =
            ITEMS.register("shark_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.SHARK.get(), 0x2A3B47, 0xC9D6DA,
                    new net.minecraft.world.item.Item.Properties()));
    public static final DeferredItem<net.minecraft.world.item.SpawnEggItem> LAMP_ANGLER_SPAWN_EGG =
            ITEMS.register("lamp_angler_spawn_egg", () -> new net.minecraft.world.item.SpawnEggItem(
                    ModEntities.LAMP_ANGLER.get(), 0x0E1C2B, 0x8CE9FF,
                    new net.minecraft.world.item.Item.Properties()));


    private ModItems() {
    }
}
