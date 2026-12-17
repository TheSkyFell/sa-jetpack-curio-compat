package com.mintmachine.jetpackcompat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

/** The Accessories data files: which items go where, and that they agree with the ids the code acts on. */
class DataFilesTest {
    private static final String CURIOS_JETPACK = "create_sa:curios_jetpack";

    private static JsonObject read(String path) throws IOException {
        InputStream in = DataFilesTest.class.getResourceAsStream("/data/" + path);
        assertNotNull(in, "missing data/" + path);
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    /** Ids of a tag file's list, whether written as "id" or {"id": ..., "required": false}. */
    private static Set<String> ids(JsonObject tag, String key) {
        Set<String> out = new HashSet<>();
        JsonArray list = tag.has(key) ? tag.getAsJsonArray(key) : new JsonArray();
        for (JsonElement e : list) {
            out.add(e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString());
        }
        return out;
    }

    private static Set<String> strings(Set<ResourceLocation> ids) {
        Set<String> out = new HashSet<>();
        ids.forEach(id -> out.add(id.toString()));
        return out;
    }

    @Test
    void everyJetpackGoesInTheJetpackSlot() throws IOException {
        JsonObject jetpack = read("accessories/tags/item/jetpack.json");
        assertFalse(jetpack.get("replace").getAsBoolean(), "must add to other mods' jetpack items, not replace them");
        Set<String> expected = strings(JetpackItems.SA_JETPACKS);
        expected.add(CURIOS_JETPACK);
        expected.add(JetpackItems.NJ_JETPACK.toString());
        assertEquals(expected, ids(jetpack, "values"));
    }

    @Test
    void theCuriosJetpackLeavesTheBackSlot() throws IOException {
        JsonObject back = read("curios/tags/item/back.json");
        assertFalse(back.get("replace").getAsBoolean(), "must not clear other mods' back items");
        assertTrue(ids(back, "values").isEmpty());
        assertEquals(Set.of(CURIOS_JETPACK), ids(back, "remove"));
    }

    @Test
    void playersGetOneJetpackSlotAndTwoTankSlots() throws IOException {
        JsonObject jetpack = read("sa_jetpack_curio_compat/accessories/slot/" + JetpackItems.JETPACK_SLOT + ".json");
        JsonObject tank = read("sa_jetpack_curio_compat/accessories/slot/" + JetpackItems.TANK_SLOT + ".json");
        assertEquals(1, jetpack.get("amount").getAsInt());
        assertEquals(2, tank.get("amount").getAsInt());
        for (JsonObject slot : new JsonObject[] {jetpack, tank}) {
            assertEquals("set", slot.get("operation").getAsString());
            assertEquals("accessories:tag", slot.getAsJsonArray("validators").get(0).getAsString());
        }
        JsonObject players = read("sa_jetpack_curio_compat/accessories/entity/players.json");
        assertEquals("minecraft:player", players.getAsJsonArray("entities").get(0).getAsString());
        Set<String> slots = new HashSet<>();
        players.getAsJsonArray("slots").forEach(e -> slots.add(e.getAsString()));
        assertEquals(Set.of(JetpackItems.JETPACK_SLOT, JetpackItems.TANK_SLOT), slots);
    }

    @Test
    void theTankSlotTakesEveryTankTheCodeKnows() throws IOException {
        Set<String> expected = strings(JetpackItems.FUELING_TANKS);
        expected.addAll(strings(JetpackItems.FILLING_TANKS));
        expected.add(JetpackItems.CREATIVE_TANK.toString());
        assertEquals(expected, ids(read("accessories/tags/item/tank.json"), "values"));
    }

    @Test
    void noCuriosSlotFilesAreLeft() {
        for (String path : new String[] {"curios/tags/item/body.json", "curios/tags/item/tank.json",
                "sa_jetpack_curio_compat/curios/slots/body.json", "sa_jetpack_curio_compat/curios/slots/tank.json"}) {
            assertNull(DataFilesTest.class.getResourceAsStream("/data/" + path), "left over: data/" + path);
        }
    }
}
