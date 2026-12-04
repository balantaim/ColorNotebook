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

package com.martinatanasov.oasis.model;

import androidx.annotation.NonNull;

import java.time.Instant;

public record UpdateEventDto(@NonNull String row_id,
                             @NonNull String title, @NonNull String location, @NonNull String node,
                             int color, int avatar,
                             int startYear, int startMonth, int startDay, int startHour,
                             int startMinutes,
                             int endYear, int endMonth, int endDay, int endHour, int endMinutes,
                             @NonNull Instant createdDate, @NonNull Instant modifiedDate,
                             int allDay, int soundNotifications, int silentNotifications,
                             int version) {

}
