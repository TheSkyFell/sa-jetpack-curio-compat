package com.mintmachine.jetpackcompat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

/** The Curios data files: which items go where, and that they agree with the ids the code acts on. */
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
    void everyJetpackGoesInTheBodySlot() throws IOException {
        JsonObject body = read("curios/tags/item/body.json");
        assertFalse(body.get("replace").getAsBoolean(), "must add to other mods' body items, not replace them");
        Set<String> expected = strings(JetpackItems.SA_JETPACKS);
        expected.add(CURIOS_JETPACK);
        expected.add(JetpackItems.NJ_JETPACK.toString());
        assertEquals(expected, ids(body, "values"));
    }

    @Test
    void theCuriosJetpackLeavesTheBackSlot() throws IOException {
        JsonObject back = read("curios/tags/item/back.json");
        assertFalse(back.get("replace").getAsBoolean(), "must not clear other mods' back items");
        assertTrue(ids(back, "values").isEmpty());
        assertEquals(Set.of(CURIOS_JETPACK), ids(back, "remove"));
    }

    @Test
    void playersGetOneBodySlotAndTheTankSlot() throws IOException {
        assertEquals(1, read("sa_jetpack_curio_compat/curios/slots/body.json").get("size").getAsInt());
        assertEquals(2, read("sa_jetpack_curio_compat/curios/slots/tank.json").get("size").getAsInt());
        for (String slot : new String[] {"body", "tank"}) {
            JsonObject entities = read("sa_jetpack_curio_compat/curios/entities/" + slot + ".json");
            assertEquals("minecraft:player", entities.getAsJsonArray("entities").get(0).getAsString());
            assertEquals(slot, entities.getAsJsonArray("slots").get(0).getAsString());
        }
    }

    @Test
    void theTankSlotTakesEveryTankTheCodeKnows() throws IOException {
        Set<String> expected = strings(JetpackItems.FUELING_TANKS);
        expected.addAll(strings(JetpackItems.FILLING_TANKS));
        expected.add(JetpackItems.CREATIVE_TANK.toString());
        assertEquals(expected, ids(read("curios/tags/item/tank.json"), "values"));
    }
}
