package com.ocle_42.randomattribute.compat;

import com.mojang.logging.LogUtils;
import com.ocle_42.randomattribute.RandomAttributes;
import jeresources.api.IDungeonRegistry;
import jeresources.api.IJERAPI;
import jeresources.compatibility.api.JERAPI;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@SuppressWarnings("removal")
public final class RandomAttributesJerIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation COMMON_TABLE =
            new ResourceLocation(RandomAttributes.MODID, "jer/structure_common");
    private static final ResourceLocation RUINED_PORTAL_TABLE =
            new ResourceLocation(RandomAttributes.MODID, "jer/ruined_portal");

    private static final String[] COMMON_STRUCTURES = {
            "desert_pyramid", "jungle_temple", "simple_dungeon", "igloo",
            "stronghold_corridor", "stronghold_library", "stronghold_crossing",
            "woodland_mansion", "buried_treasure", "pillager_outpost",
            "nether_fortress", "bastion_treasure", "bastion_other", "bastion_bridge",
            "bastion_hoglin_stable", "ancient_city", "bonus_chest"
    };

    private RandomAttributesJerIntegration() {
    }

    public static void register() {
        try {
            IJERAPI api = JERAPI.getInstance();
            IDungeonRegistry dungeon = api.getDungeonRegistry();
            for (String structure : COMMON_STRUCTURES) {
                registerSource(dungeon, structure, COMMON_TABLE);
            }
            registerSource(dungeon, "ruined_portal", RUINED_PORTAL_TABLE);
            LOGGER.info("Registered {} reforge template chest sources with JER", COMMON_STRUCTURES.length + 1);
        } catch (Throwable t) {
            LOGGER.warn("Could not register reforge template sources with JER", t);
        }
    }

    private static void registerSource(IDungeonRegistry dungeon, String structure, ResourceLocation table) {
        String category = RandomAttributes.MODID + ":reforge_template/" + structure;
        dungeon.registerCategory(category, "jer." + RandomAttributes.MODID + ".structure." + structure);
        dungeon.registerChest(category, table);
    }
}
