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

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.martinatanasov.oasis.BuildConfig;
import com.martinatanasov.oasis.R;
import com.martinatanasov.oasis.model.AddEventDTO;
import com.martinatanasov.oasis.model.UserEventDTO;
import com.martinatanasov.oasis.repository.PreferencesManager;
import com.martinatanasov.oasis.service.EventService;
import com.martinatanasov.oasis.service.EventServiceImpl;
import com.martinatanasov.oasis.util.AppSettings;
import com.martinatanasov.oasis.util.ScreenManager;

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

public class BackupActivity extends AppCompatActivity implements AppSettings {

    private final ActivityResultLauncher<String> createDocumentLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"),
            uri -> {
                if (uri != null) {
                    performExport(uri);
                }
            }
    );
    private final ActivityResultLauncher<String[]> openDocumentLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    performImport(uri);
                }
            }
    );
    private EventService eventService;
    private Button btnExport, btnImport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        updateAppSettings();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        eventService = new EventServiceImpl(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_backup);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_custom_arrow);
        }

        new ScreenManager(this, findViewById(R.id.toolbar_backup));

        btnExport = findViewById(R.id.btnExport);
        btnImport = findViewById(R.id.btnImport);

        btnExport.setOnClickListener(v -> createDocumentLauncher.launch("oasis_backup.json"));
        btnImport.setOnClickListener(v -> openDocumentLauncher.launch(
                new String[]{"application/json", "*/*", "text/plain", "text/json", "application/octet-stream"})
        );
    }

    private void performExport(Uri uri) {
        try {
            List<UserEventDTO> events = eventService.getUserEventDto();
            if (events == null || events.isEmpty()) {
                Toast.makeText(this, R.string.no_events_to_export, Toast.LENGTH_SHORT).show();
                return;
            }

            JSONObject root = new JSONObject();
            int parserVersion = 1;
            try {
                parserVersion = Integer.parseInt(BuildConfig.JSON_PARSER_VERSION);
            } catch (Exception ignored) {
            }
            root.put("JSON_PARSER_VERSION", parserVersion);
            root.put("exported_at", Instant.now().toEpochMilli());

            JSONArray jsonEvents = new JSONArray();
            for (UserEventDTO e : events) {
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

            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os != null) {
                    os.write(root.toString(4).getBytes());
                    Toast.makeText(this, R.string.backup_success, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.backup_error) + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void performImport(Uri uri) {
        try {
            StringBuilder stringBuilder = new StringBuilder();
            try (InputStream is = getContentResolver().openInputStream(uri);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
            }

            JSONObject root = new JSONObject(stringBuilder.toString());
            int version = root.optInt("JSON_PARSER_VERSION", -1);
            int expectedVersion = 1;
            try {
                expectedVersion = Integer.parseInt(BuildConfig.JSON_PARSER_VERSION);
            } catch (Exception ignored) {
            }

            if (version != expectedVersion) {
                Toast.makeText(this, R.string.unsupported_version_error, Toast.LENGTH_LONG).show();
                return;
            }

            JSONArray jsonEvents = root.getJSONArray("events");
            List<AddEventDTO> importedEvents = new ArrayList<>();
            for (int i = 0; i < jsonEvents.length(); i++) {
                JSONObject obj = jsonEvents.getJSONObject(i);
                AddEventDTO dto = new AddEventDTO(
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

            List<UserEventDTO> existingEvents = eventService.getUserEventDto();
            if (existingEvents == null || existingEvents.isEmpty()) {
                for (AddEventDTO dto : importedEvents) {
                    eventService.addEvent(dto);
                }
                Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
            } else {
                showImportDecisionDialog(importedEvents);
            }

        } catch (JSONException e) {
            Toast.makeText(this, R.string.invalid_json_error, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.import_error) + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showImportDecisionDialog(List<AddEventDTO> importedEvents) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.import_dialog_title);
        builder.setMessage(R.string.import_dialog_message);
        builder.setPositiveButton(R.string.import_option_replace, (dialog, which) -> {
            eventService.deleteAllEvents();
            for (AddEventDTO dto : importedEvents) {
                eventService.addEvent(dto);
            }
            Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
        });
        builder.setNeutralButton(R.string.import_option_merge, (dialog, which) -> {
            for (AddEventDTO dto : importedEvents) {
                eventService.addEvent(dto);
            }
            Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton(R.string.import_option_cancel, (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void updateAppSettings() {
        PreferencesManager preferencesManager = new PreferencesManager(this);
        int theme = preferencesManager.getCurrentTheme();
        switch (theme) {
            case 1 -> setTheme(R.style.Theme_BlueColorNotebook);
            case 2 -> setTheme(R.style.Theme_DarkColorNotebook);
            default -> setTheme(R.style.Theme_DefaultColorNotebook);
        }
    }

}
