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

package com.martinatanasov.oasis.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import androidx.test.core.app.ApplicationProvider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class FileServiceImplTest {

    private FileService fileService;

    @Before
    public void setUp() {
        fileService = new FileServiceImpl(ApplicationProvider.getApplicationContext());
    }

    @Test
    public void testValidateJsonFormat() {
        assertTrue(fileService.validateJsonFormat("{\"JSON_PARSER_VERSION\": 1, \"events\": []}"));
        assertFalse(fileService.validateJsonFormat("invalid json"));
        assertFalse(fileService.validateJsonFormat(""));
        assertFalse(fileService.validateJsonFormat(null));
    }

    @Test
    public void testIsVersionSupported() {
        assertTrue(fileService.isVersionSupported(1, 1));
        assertFalse(fileService.isVersionSupported(2, 1));
        assertFalse(fileService.isVersionSupported(0, 1));
    }

    @Test
    public void testExtractEventsMissingEventFieldsThrowsException() {
        try {
            JSONObject root = new JSONObject();
            root.put("JSON_PARSER_VERSION", 1);
            root.put("exported_at", System.currentTimeMillis());

            JSONArray jsonEvents = new JSONArray();
            JSONObject eventObj = new JSONObject();
            eventObj.put("title", null);
            eventObj.put("node", null);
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
            eventObj.put("createdDate", null);
            eventObj.put("modifiedDate", System.currentTimeMillis());
            eventObj.put("allDay", 0);
            eventObj.put("soundNotifications", 1);
            eventObj.put("silentNotifications", 0);
            eventObj.put("version", 0);
            jsonEvents.put(eventObj);
            root.put("events", jsonEvents);

            fileService.extractEvents(root.toString());
            fail("Expected JSONException due to missing title field, but no exception was thrown.");
        } catch (JSONException e) {
            assertNotNull(e);
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("title") || e.getMessage().contains("No value"));
        } catch (Exception e) {
            fail("Expected JSONException but caught: " + e.getClass().getName());
        }
    }

    @Test
    public void testExtractEventsMissingStartYearThrowsException() {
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
            // Deliberately missing "startYear" field to test strict validation without fallback values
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

            fileService.extractEvents(root.toString());
            fail("Expected JSONException due to missing startYear field, but no exception was thrown.");
        } catch (JSONException e) {
            assertNotNull(e);
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("startYear") || e.getMessage().contains("No value"));
        } catch (Exception e) {
            fail("Expected JSONException but caught: " + e.getClass().getName());
        }
    }

}
