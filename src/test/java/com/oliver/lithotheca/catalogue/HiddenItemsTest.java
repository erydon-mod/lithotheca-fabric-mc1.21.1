package com.oliver.lithotheca.catalogue;

import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HiddenItemsTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.createGameVersion();
        Bootstrap.initialize();
    }

    @Test
    void petrifiedOakIsSearchableWithoutOperatorPrivileges() {
        assertTrue(entry(Items.PETRIFIED_OAK_SLAB).searchText().contains("hidden blocks"));
        assertFalse(CatalogueItems.isOperatorUtility(Registries.ITEM.getId(Items.PETRIFIED_OAK_SLAB)));
        assertFalse(entry(Items.STONE).searchText().contains("hidden"));
    }

    @Test
    void operatorUtilitiesAreSearchableAndStillRequireOperatorAccess() {
        for (Item item : List.of(Items.DEBUG_STICK, Items.COMMAND_BLOCK_MINECART, Items.COMMAND_BLOCK,
                Items.CHAIN_COMMAND_BLOCK, Items.REPEATING_COMMAND_BLOCK, Items.JIGSAW, Items.STRUCTURE_BLOCK,
                Items.STRUCTURE_VOID, Items.BARRIER, Items.LIGHT)) {
            var entry = entry(item);
            assertTrue(CatalogueItems.isOperatorUtility(entry.id()), item::toString);
            assertTrue(entry.searchText().contains("operator utilities"), item::toString);
            assertTrue(entry.searchText().contains("hidden blocks"), item::toString);
            assertTrue(entry.searchText().contains(entry.id().getPath().replace('_', ' ')), item::toString);
            assertTrue(entry.stack().isOf(item));
        }
        var stick = entry(Items.DEBUG_STICK);
        assertTrue(stick.searchText().contains("debugstick"));
        assertTrue(stick.searchText().contains("minecraft:debug_stick"));
        assertFalse(CatalogueItems.includes(Items.STICK, stick.id()));
        assertFalse(CatalogueItems.includes(Items.DEBUG_STICK, Registries.ITEM.getId(Items.STICK)));
        assertFalse(CatalogueItems.includes(Items.MINECART, Registries.ITEM.getId(Items.MINECART)));
    }

    private static CatalogueEntry entry(Item item) {
        var id = Registries.ITEM.getId(item);
        assertTrue(CatalogueItems.includes(item, id), item::toString);
        var facts = CatalogueClassifier.classify(id, CatalogueClassifier.UNKNOWN, List.of());
        return CatalogueClassifier.entry(id, facts, List.of(), id.getPath());
    }
}
