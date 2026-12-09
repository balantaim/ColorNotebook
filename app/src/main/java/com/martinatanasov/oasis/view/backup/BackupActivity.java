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
import com.martinatanasov.oasis.exception.JsonUnsupportedVersionException;
import com.martinatanasov.oasis.model.AddEventDto;
import com.martinatanasov.oasis.model.UserEventDto;
import com.martinatanasov.oasis.repository.PreferencesManager;
import com.martinatanasov.oasis.service.EventService;
import com.martinatanasov.oasis.service.EventServiceImpl;
import com.martinatanasov.oasis.service.FileService;
import com.martinatanasov.oasis.service.FileServiceImpl;
import com.martinatanasov.oasis.util.AppSettings;
import com.martinatanasov.oasis.util.ScreenManager;

import org.json.JSONException;

import java.util.List;

public class BackupActivity extends AppCompatActivity implements AppSettings {

    Button btnExport, btnImport;
    private EventService eventService;
    private FileService fileService;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        updateAppSettings();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        eventService = new EventServiceImpl(this);
        fileService = new FileServiceImpl(this);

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
            List<UserEventDto> events = eventService.getUserEventDto();
            if (events == null || events.isEmpty()) {
                Toast.makeText(this, R.string.no_events_to_export, Toast.LENGTH_SHORT).show();
                return;
            }

            fileService.writeBackup(uri, events, BuildConfig.JSON_PARSER_VERSION);
            Toast.makeText(this, R.string.backup_success, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.backup_error) + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void performImport(Uri uri) {
        try {
            // 1. Read file content
            String content = fileService.readContent(uri);
            // 2. Validate valid JSON format
            if (!fileService.validateJsonFormat(content)) {
                Toast.makeText(this, R.string.invalid_json_error, Toast.LENGTH_LONG).show();
                return;
            }
            // 3. Extract events (includes version validation via FileService)
            List<AddEventDto> importedEvents = fileService.extractEvents(content);
            // 4. Proceed with database logic based on existing events
            List<UserEventDto> existingEvents = eventService.getUserEventDto();
            if (existingEvents == null || existingEvents.isEmpty()) {
                for (AddEventDto dto : importedEvents) {
                    eventService.addEvent(dto);
                }
                Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
            } else {
                showImportDecisionDialog(importedEvents);
            }

        } catch (JsonUnsupportedVersionException e) {
            Toast.makeText(this, R.string.unsupported_version_error, Toast.LENGTH_LONG).show();
        } catch (JSONException e) {
            Toast.makeText(this, R.string.invalid_json_error, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.import_error) + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showImportDecisionDialog(List<AddEventDto> importedEvents) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.import_dialog_title);
        builder.setMessage(R.string.import_dialog_message);
        builder.setPositiveButton(R.string.import_option_replace, (dialog, which) -> {
            eventService.deleteAllEvents();
            for (AddEventDto dto : importedEvents) {
                eventService.addEvent(dto);
            }
            Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
        });
        builder.setNeutralButton(R.string.import_option_merge, (dialog, which) -> {
            for (AddEventDto dto : importedEvents) {
                eventService.addEvent(dto);
            }
            Toast.makeText(this, R.string.import_success, Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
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
            case 1 -> setTheme(R.style.Theme_YellowCanaryColorNotebook);
            case 2 -> setTheme(R.style.Theme_OrangeColorNotebook);
            case 3 -> setTheme(R.style.Theme_ChristmasRedColorNotebook);
            case 4 -> setTheme(R.style.Theme_PinkColorNotebook);
            case 5 -> setTheme(R.style.Theme_BlueColorNotebook);
            case 6 -> setTheme(R.style.Theme_VioletColorNotebook);
            case 7 -> setTheme(R.style.Theme_BrownColorNotebook);
            case 8 -> setTheme(R.style.Theme_DarkColorNotebook);
            default -> setTheme(R.style.Theme_DefaultColorNotebook);
        }
    }

}
