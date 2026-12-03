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

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import com.martinatanasov.oasis.BuildConfig;
import com.martinatanasov.oasis.exception.JsonParserVersionException;
import com.martinatanasov.oasis.model.AddEventDto;
import com.martinatanasov.oasis.model.UserEventDto;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class FileServiceImpl implements FileService {

    private static final String JSON_PARSER_VERSION_NAME = "JSON_PARSER_VERSION";
    private final Context context;

    public FileServiceImpl(Context context) {
        this.context = context;
    }

    @Override
    public void writeBackup(Uri uri, List<UserEventDto> events, int parserVersion) throws Exception {
        JSONObject root = new JSONObject();
        root.put(JSON_PARSER_VERSION_NAME, parserVersion);
        root.put("exported_at", Instant.now().toEpochMilli());

        JSONArray jsonEvents = new JSONArray();
        for (UserEventDto e : events) {
            JSONObject obj = new JSONObject();
            obj.put("title", e.txtEventTitle());
            obj.put("location", e.txtEventLocation());
            obj.put("node", e.txtNode());
            obj.put("color", e.int_color_picker());
            obj.put("avatar", e.int_avatar_picker());
            obj.put("startYear", e.int_start_year());
            obj.put("startMonth", (int) e.byte_start_month());
            obj.put("startDay", (int) e.byte_start_day());
            obj.put("startHour", (int) e.byte_start_hour());
            obj.put("startMinutes", (int) e.byte_start_minutes());
            obj.put("endYear", e.int_end_year());
            obj.put("endMonth", (int) e.byte_end_month());
            obj.put("endDay", (int) e.byte_end_day());
            obj.put("endHour", (int) e.byte_end_hour());
            obj.put("endMinutes", (int) e.byte_end_minutes());
            obj.put("createdDate", e.instant_created_date().toEpochMilli());
            obj.put("modifiedDate", e.instant_modified_date().toEpochMilli());
            obj.put("allDay", e.int_all_day());
            obj.put("soundNotifications", e.int_sound_notifications());
            obj.put("silentNotifications", e.int_silent_notifications());
            obj.put("version", e.int_version());
            jsonEvents.put(obj);
        }
        root.put("events", jsonEvents);

        ContentResolver resolver = context.getContentResolver();
        try (OutputStream os = resolver.openOutputStream(uri)) {
            if (os != null) {
                os.write(root.toString(4).getBytes());
            } else {
                throw new Exception("Could not open output stream for URI: " + uri);
            }
        }
    }

    @Override
    public String readContent(Uri uri) throws Exception {
        ContentResolver resolver = context.getContentResolver();
        StringBuilder stringBuilder = new StringBuilder();
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) {
                throw new Exception("File not found or cannot be opened: " + uri);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
            }
        }
        return stringBuilder.toString();
    }

    @Override
    public boolean validateJsonFormat(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        try {
            new JSONObject(content);
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    @Override
    public boolean isVersionSupported(int version, int expectedVersion) {
        return version == expectedVersion;
    }

    @Override
    public List<AddEventDto> extractEvents(String content) throws Exception {
        JSONObject root = new JSONObject(content);
        int version = root.optInt(JSON_PARSER_VERSION_NAME, -1);
        int expectedVersion = BuildConfig.JSON_PARSER_VERSION;

        if (!isVersionSupported(version, expectedVersion)) {
            throw new JsonParserVersionException("Unsupported " + JSON_PARSER_VERSION_NAME + ": " + version);
        }

        JSONArray jsonEvents = root.getJSONArray("events");
        List<AddEventDto> importedEvents = new ArrayList<>();
        for (int i = 0; i < jsonEvents.length(); i++) {
            JSONObject obj = jsonEvents.getJSONObject(i);
            AddEventDto dto = new AddEventDto(
                    obj.optString("title", ""),
                    obj.optString("location", ""),
                    obj.optString("node", ""),
                    obj.optInt("color", 0),
                    obj.optInt("avatar", 0),
                    obj.optInt("startYear", 2023),
                    obj.optInt("startMonth", 0),
                    obj.optInt("startDay", 1),
                    obj.optInt("startHour", 0),
                    obj.optInt("startMinutes", 0),
                    obj.optInt("endYear", 2023),
                    obj.optInt("endMonth", 0),
                    obj.optInt("endDay", 1),
                    obj.optInt("endHour", 0),
                    obj.optInt("endMinutes", 0),
                    Instant.ofEpochMilli(obj.optLong("createdDate", Instant.now().toEpochMilli())),
                    Instant.ofEpochMilli(obj.optLong("modifiedDate", Instant.now().toEpochMilli())),
                    obj.optInt("allDay", 0),
                    obj.optInt("soundNotifications", 0),
                    obj.optInt("silentNotifications", 0),
                    obj.optInt("version", 0)
            );
            importedEvents.add(dto);
        }
        return importedEvents;
    }

}
