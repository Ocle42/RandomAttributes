package com.ocle_42.randomattribute;

import com.ocle_42.randomattribute.client.ClientModEvents;
import com.ocle_42.randomattribute.config.ModConfig;
import com.ocle_42.randomattribute.registry.ModAttributes;
import com.ocle_42.randomattribute.registry.ModItems;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;

import java.util.Random;

@SuppressWarnings({"all", "deprecation", "removal"})
@Mod(RandomAttributes.MODID)
public class RandomAttributes {
    public static final String MODID = "randomattributes";
    public static final String MOD_NS = MODID;
    public static final Random RANDOM = RandomAttributeUtil.RANDOM;
    public static final RegistryObject<Item> REFORGE_TEMPLATE = ModItems.REFORGE_TEMPLATE;

    public RandomAttributes() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModAttributes.register(modEventBus);
        RandomAttributeUtil.GLM.register(modEventBus);
        
        ModItems.register(modEventBus);
        RandomAttributeUtil.RECIPE_SERIALIZERS.register(modEventBus);
        
        modEventBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC, "Ocle_42/RandomAttributes/main.toml");

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientModEvents.register(modEventBus);
        }
    }

    private void addCreative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.INGREDIENTS) {
            event.accept(REFORGE_TEMPLATE.get());
        }
    }

    public static ItemStack createGuideBook() {
        return RandomAttributeUtil.createGuideBook();
    }

    public static boolean shouldShowExclusiveRainbowGlint(ItemStack stack) {
        return RandomAttributeUtil.shouldShowExclusiveRainbowGlint(stack);
    }
}
