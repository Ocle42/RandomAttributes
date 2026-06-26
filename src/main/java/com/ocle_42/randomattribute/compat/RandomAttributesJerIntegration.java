package com.ocle_42.randomattribute.compat;

import com.mojang.logging.LogUtils;
import com.ocle_42.randomattribute.RandomAttributes;
import jeresources.api.IDungeonRegistry;
import jeresources.compatibility.api.JERAPI;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@SuppressWarnings("removal")
public final class RandomAttributesJerIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();

    private RandomAttributesJerIntegration() {
    }

    public static void register() {
        try {
            IDungeonRegistry dungeon = JERAPI.getInstance().getDungeonRegistry();
            register(dungeon, "simple_dungeon", 2);
            register(dungeon, "igloo", 2);
            register(dungeon, "desert_pyramid", 3);
            register(dungeon, "jungle_temple", 3);
            register(dungeon, "ruined_portal", 3);
            register(dungeon, "buried_treasure", 4);
            register(dungeon, "pillager_outpost", 4);
            register(dungeon, "stronghold_corridor", 5);
            register(dungeon, "stronghold_crossing", 5);
            register(dungeon, "nether_fortress", 5);
            register(dungeon, "bastion_other", 6);
            register(dungeon, "bastion_bridge", 6);
            register(dungeon, "bastion_hoglin_stable", 7);
            register(dungeon, "stronghold_library", 8);
            register(dungeon, "bastion_treasure", 10);
            register(dungeon, "woodland_mansion", 10);
            register(dungeon, "ancient_city", 12);
            LOGGER.info("Registered reforge template chest sources with JER");
        } catch (Throwable t) {
            LOGGER.warn("Could not register reforge template sources with JER", t);
        }
    }

    private static void register(IDungeonRegistry dungeon, String structure, int percent) {
        String category = RandomAttributes.MODID + ":reforge_template/" + structure;
        dungeon.registerCategory(category, "jer." + RandomAttributes.MODID + ".structure." + structure);
        dungeon.registerChest(category, new ResourceLocation(RandomAttributes.MODID, "jer/c" + percent));
    }
}
