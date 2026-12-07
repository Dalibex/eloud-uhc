package me.dalibex.UHC_DBasic.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import me.dalibex.UHC_DBasic.gamemodes.resourcerush.ResourceRushObjectiveTracker;

class ItemSpriteResolverTest {

    @Test void ordinaryItemUsesItemsAtlasAndMaterialPath() {
        ItemSpriteResolver.SpriteReference sprite = ItemSpriteResolver.defaultReference(
                "minecraft", "breeze_rod", false);

        assertEquals("minecraft:items", sprite.atlas().asString());
        assertEquals("minecraft:item/breeze_rod", sprite.sprite().asString());
    }

    @Test void ordinaryBlockUsesBlocksAtlas() {
        ItemSpriteResolver.SpriteReference sprite = ItemSpriteResolver.defaultReference(
                "minecraft", "diamond_block", true);

        assertEquals("minecraft:blocks", sprite.atlas().asString());
        assertEquals("minecraft:block/diamond_block", sprite.sprite().asString());
    }

    @Test void dynamicAndModelExceptionsUseExistingVanillaSprites() {
        assertEquals("minecraft:item/recovery_compass_16",
                ItemSpriteResolver.resolve(Material.RECOVERY_COMPASS).sprite().asString());
        assertEquals("minecraft:item/brewing_stand",
                ItemSpriteResolver.resolve(Material.BREWING_STAND).sprite().asString());
        assertEquals("minecraft:block/damaged_anvil_top",
                ItemSpriteResolver.resolve(Material.DAMAGED_ANVIL).sprite().asString());
        assertEquals("minecraft:block/ancient_debris_side",
                ItemSpriteResolver.resolve(Material.ANCIENT_DEBRIS).sprite().asString());
        assertEquals("minecraft:container/slot/helmet",
                ItemSpriteResolver.resolve(Material.PLAYER_HEAD).sprite().asString());
    }

    @Test void airCannotBeDisplayed() {
        assertThrows(IllegalArgumentException.class,
                () -> ItemSpriteResolver.resolve(Material.AIR));
    }

    /** Pool materials that are blocks; {@code Material.isBlock()} cannot run without a server. */
    private static final Set<Material> BLOCK_MATERIALS = Set.of(
            Material.DIAMOND_BLOCK, Material.YELLOW_STAINED_GLASS, Material.CRYING_OBSIDIAN,
            Material.DEEPSLATE_GOLD_ORE, Material.RAW_GOLD_BLOCK, Material.GILDED_BLACKSTONE,
            Material.DETECTOR_RAIL, Material.LIGHTNING_ROD, Material.BOOKSHELF,
            Material.NETHER_WART_BLOCK, Material.NETHER_WART);

    /** Pool materials that are plain items. A new pool entry fails until it is classified here. */
    private static final Set<Material> ITEM_MATERIALS = Set.of(
            Material.GOLDEN_APPLE, Material.SPYGLASS, Material.LAVA_BUCKET, Material.SADDLE,
            Material.ENDER_PEARL, Material.DIAMOND_HOE, Material.BLAZE_ROD, Material.GHAST_TEAR,
            Material.GLOW_ITEM_FRAME, Material.MUSIC_DISC_TEARS, Material.GOLDEN_CARROT,
            Material.PAINTING, Material.MAGMA_CREAM, Material.LEAD,
            Material.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, Material.DIAMOND_CHESTPLATE,
            Material.TURTLE_HELMET, Material.FIRE_CHARGE, Material.NETHERITE_SCRAP,
            Material.POISONOUS_POTATO, Material.PHANTOM_MEMBRANE, Material.PUMPKIN_PIE,
            Material.HONEY_BOTTLE, Material.RABBIT_FOOT, Material.MAP, Material.AMETHYST_SHARD,
            Material.FERMENTED_SPIDER_EYE, Material.WARPED_FUNGUS_ON_A_STICK,
            Material.GLOW_BERRIES, Material.NAME_TAG, Material.DIAMOND_AXE);

    /** Sprites checked against the vanilla 26.3 client jar assets. */
    private static final Map<Material, String> EXPECTED_EXCEPTIONS = Map.ofEntries(
            Map.entry(Material.ANVIL, "block/anvil"),
            Map.entry(Material.ANCIENT_DEBRIS, "block/ancient_debris_side"),
            Map.entry(Material.BEE_NEST, "block/bee_nest_front"),
            Map.entry(Material.BREWING_STAND, "item/brewing_stand"),
            Map.entry(Material.CAKE, "item/cake"),
            Map.entry(Material.CAMPFIRE, "item/campfire"),
            Map.entry(Material.CLOCK, "item/clock_00"),
            Map.entry(Material.COMPASS, "item/compass_16"),
            Map.entry(Material.CROSSBOW, "item/crossbow_standby"),
            Map.entry(Material.DISPENSER, "block/dispenser_front"),
            Map.entry(Material.DRIED_GHAST, "block/dried_ghast_hydration_0_south"),
            Map.entry(Material.ENCHANTING_TABLE, "block/enchanting_table_top"),
            Map.entry(Material.HONEY_BLOCK, "block/honey_block_side"),
            Map.entry(Material.JUKEBOX, "block/jukebox_side"),
            Map.entry(Material.LECTERN, "block/lectern_front"),
            Map.entry(Material.NETHER_WART, "item/nether_wart"),
            Map.entry(Material.PISTON, "block/piston_side"),
            Map.entry(Material.PLAYER_HEAD, "container/slot/helmet"),
            Map.entry(Material.RECOVERY_COMPASS, "item/recovery_compass_16"),
            Map.entry(Material.RESPAWN_ANCHOR, "block/respawn_anchor_side0"),
            Map.entry(Material.SOUL_LANTERN, "item/soul_lantern"),
            Map.entry(Material.TARGET, "block/target_side"),
            Map.entry(Material.TNT, "block/tnt_side"));

    @Test void everyChapterPoolMaterialResolvesToTheExpectedSprite() {
        ResourceRushObjectiveTracker tracker = new ResourceRushObjectiveTracker();
        Map<Material, String> actual = new LinkedHashMap<>();
        Map<Material, String> expected = new LinkedHashMap<>();

        for (int chapter = 1; chapter <= 8; chapter++) {
            for (Material material : tracker.candidatesForChapter(chapter)) {
                if (!EXPECTED_EXCEPTIONS.containsKey(material)) {
                    int classes = (BLOCK_MATERIALS.contains(material) ? 1 : 0)
                            + (ITEM_MATERIALS.contains(material) ? 1 : 0);
                    assertEquals(1, classes, material + " must be classified exactly once");
                }
                boolean block = BLOCK_MATERIALS.contains(material);
                actual.put(material, ItemSpriteResolver.resolve(material, () -> block)
                        .sprite().value());
                expected.put(material, EXPECTED_EXCEPTIONS.getOrDefault(material,
                        (block ? "block/" : "item/") + material.name().toLowerCase(java.util.Locale.ROOT)));
            }
        }
        assertEquals(expected, actual);
    }
}
