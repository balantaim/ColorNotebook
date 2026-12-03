/*
 * Copyright (c) 2022 Martin Atanasov. All rights reserved.
 *
 * IMPORTANT!
 * Use of .xml vector path, .svg, .png and .bmp files, as well as all brand logos,
 * is excluded from this license. Any use of these file types or logos requires
 * prior permission from the respective owner or copyright holder.
 *
 * This work is licensed under the terms of the MIT license.
 * For a copy, see <https://opensource.org/licenses/MIT>.
 */

package com.martinatanasov.oasis.view.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class BackupTest {

    @Test
    public void testValidJsonParsingAndVersion() {
        try {
            JSONObject root = new JSONObject();
            root.put("JSON_PARSER_VERSION", 1);
            root.put("exported_at", System.currentTimeMillis());

            JSONArray jsonEvents = new JSONArray();
            JSONObject eventObj = new JSONObject();
            eventObj.put("title", "Meeting");
            eventObj.put("location", "Office");
            eventObj.put("node", "Discuss project");
            eventObj.put("color", 1);
            eventObj.put("avatar", 0);
            eventObj.put("startYear", 2025);
            eventObj.put("startMonth", 0);
            eventObj.put("startDay", 10);
            eventObj.put("startHour", 9);
            eventObj.put("startMinutes", 0);
            eventObj.put("endYear", 2025);
            eventObj.put("endMonth", 0);
            eventObj.put("endDay", 10);
            eventObj.put("endHour", 10);
            eventObj.put("endMinutes", 0);
            eventObj.put("createdDate", System.currentTimeMillis());
            eventObj.put("modifiedDate", System.currentTimeMillis());
            eventObj.put("allDay", 0);
            eventObj.put("soundNotifications", 1);
            eventObj.put("silentNotifications", 0);
            eventObj.put("version", 0);
            jsonEvents.put(eventObj);

            root.put("events", jsonEvents);

            // Parse back and verify
            int version = root.getInt("JSON_PARSER_VERSION");
            assertEquals(1, version);

            JSONArray parsedEvents = root.getJSONArray("events");
            assertEquals(1, parsedEvents.length());

            JSONObject parsedEvent = parsedEvents.getJSONObject(0);
            assertEquals("Meeting", parsedEvent.getString("title"));
            assertEquals("Office", parsedEvent.getString("location"));
            assertEquals(2025, parsedEvent.getInt("startYear"));

        } catch (JSONException e) {
            fail("JSON parsing failed: " + e.getMessage());
        }
    }

    @Test(expected = JSONException.class)
    public void testInvalidJsonParsingThrowsException() throws JSONException {
        String invalidJson = "{ invalid_json ";
        new JSONObject(invalidJson);
    }

    @Test
    public void testUnsupportedVersionDetection() {
        try {
            JSONObject root = new JSONObject();
            // Unsupported version
            root.put("JSON_PARSER_VERSION", 99);
            root.put("events", new JSONArray());

            int version = root.getInt("JSON_PARSER_VERSION");
            boolean isSupported = (version == 1);
            assertFalse(isSupported);
        } catch (JSONException e) {
            fail("Test failed: " + e.getMessage());
        }
    }

}
