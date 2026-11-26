package com.sinksea.registry;

import com.sinksea.SinkSea;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SinkSea.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SINK_SEA_TAB = TABS.register("sink_sea",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.sink_sea"))
                    .icon(() -> new ItemStack(ModItems.TIDAL_CHARM.get()))
                    .displayItems((params, output) -> {
                output.accept(ModItems.SINKSTONE.get());
                output.accept(ModItems.SINK_SAND.get());
                output.accept(ModItems.SINK_CORAL_BLOCK.get());
                output.accept(ModItems.GLOW_CRYSTAL_BLOCK.get());
                output.accept(ModItems.GLOW_CRYSTAL_CLUSTER.get());
                output.accept(ModItems.SEA_PRISM.get());
                output.accept(ModItems.ABYSS_STONE.get());
                output.accept(ModItems.PRISM_BED.get());
                output.accept(ModItems.SINK_SEA_KELP.get());
                output.accept(ModItems.SUNKEN_BRICKS.get());
                output.accept(ModItems.BROKEN_PILLAR.get());
                output.accept(ModItems.SUNKEN_BRICK_STAIRS.get());
                output.accept(ModItems.CRATE.get());
                output.accept(ModItems.SALT_CRUST.get());
                output.accept(ModItems.SALT_BLOCK.get());
                output.accept(ModItems.QUICKSAND.get());
                output.accept(ModItems.CORAL_POLYPS.get());
                output.accept(ModItems.TIDAL_CHARM.get());
                output.accept(ModItems.RUSTED_LAMP.get());
                output.accept(ModItems.SHELL_SAND.get());
                output.accept(ModItems.ANGLER_LANTERN.get());
                output.accept(ModItems.BLEACHED_CORAL_BLOCK.get());
                output.accept(ModItems.BLEACHED_CORAL_FAN.get());
                output.accept(ModItems.WEATHERED_BRICKS.get());
                output.accept(ModItems.ERODED_ROCK.get());
                output.accept(ModItems.GLOW_BLOOM.get());
                output.accept(ModItems.GIANT_KELP.get());
                output.accept(ModItems.GLOW_VINE.get());
                output.accept(ModItems.GLOW_LAMP.get());
                output.accept(ModItems.GLOW_SHARD.get());
                output.accept(ModItems.SINK_PEARL.get());
                output.accept(ModItems.ANGLER_LURE.get());
                output.accept(ModItems.SHARK_TOOTH.get());
                output.accept(ModItems.COOKED_CLAM_MEAT.get());
                output.accept(ModItems.SHARK_SCALE.get());
                output.accept(ModItems.SINK_FISH_FIN.get());
                output.accept(ModItems.GLOWFIN_SCALE.get());
                output.accept(ModItems.LUMEN_MEMBRANE.get());
                output.accept(ModItems.LUMEN_GEL.get());
                output.accept(ModItems.CLAM_MEAT.get());
                output.accept(ModItems.PURPLE_AMBER.get());
                output.accept(ModItems.RAY_BARB.get());
                output.accept(ModItems.SHARK_BITE_TEMPLATE.get());
                output.accept(ModItems.SHARK_SCALE_TEMPLATE.get());
                        output.accept(ModItems.LUMEN_HELMET.get());
                output.accept(ModItems.LUMEN_CHESTPLATE.get());
                output.accept(ModItems.LUMEN_LEGGINGS.get());
                output.accept(ModItems.LUMEN_BOOTS.get());
                output.accept(ModItems.RAY_SPEAR.get());

                output.accept(ModItems.FIN_HELMET.get());
                output.accept(ModItems.FIN_CHESTPLATE.get());
                output.accept(ModItems.FIN_LEGGINGS.get());
                output.accept(ModItems.FIN_BOOTS.get());
                output.accept(ModItems.FIN_BLADE.get());
                output.accept(ModItems.FIN_BOOSTER.get());
                output.accept(ModItems.GLOWFIN_BLADE.get());
            })
                    .build());

    private ModTabs() {
    }

    /** 刷怪蛋统一进原版"刷怪蛋"页，同时也放进本模组页，方便找。 */
    public static void onBuildTab(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
        java.util.List<net.minecraft.world.item.Item> eggs = java.util.List.of(
                ModItems.SINK_FISH_SPAWN_EGG.get(),
                ModItems.GLOW_JELLY_SPAWN_EGG.get(),
                ModItems.LUMEN_JELLY_SPAWN_EGG.get(),
                ModItems.CLAM_SPAWN_EGG.get(),
                ModItems.ABYSS_LURKER_SPAWN_EGG.get(),
                ModItems.ABYSS_RAY_SPAWN_EGG.get(),
                ModItems.LAMP_ANGLER_SPAWN_EGG.get());
        if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.SPAWN_EGGS) {
            for (net.minecraft.world.item.Item egg : eggs) {
                event.accept(egg);
            }
        }
    }

    /** 本模组标签页的 key。 */
    private static final class CreativeModeTabRegistryKey {
        static final net.minecraft.resources.ResourceKey<CreativeModeTab> SINK_SEA =
                net.minecraft.resources.ResourceKey.create(Registries.CREATIVE_MODE_TAB, SinkSea.id("sink_sea"));
    }
}
