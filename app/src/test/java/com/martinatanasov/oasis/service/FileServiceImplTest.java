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
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;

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

}
