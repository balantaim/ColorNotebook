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

package com.martinatanasov.oasis.view.main;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.martinatanasov.oasis.R;
import com.martinatanasov.oasis.model.UserEventDto;
import com.martinatanasov.oasis.util.ColorUtil;
import com.martinatanasov.oasis.view.update.UpdateActivity;

import java.util.ArrayList;
import java.util.List;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.MyViewHolder> implements Filterable {

    @NonNull
    private final Context context;
    @Nullable
    private final Activity activity;
    @NonNull
    private List<UserEventDto> userModelList;
    @NonNull
    private List<UserEventDto> userModelListFiltered;

    public CustomAdapter(@Nullable Activity activity, @NonNull Context context, @NonNull List<UserEventDto> userModel) {
        this.userModelList = userModel;
        this.userModelListFiltered = userModel;
        this.context = context;
        this.activity = activity;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.event_row, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        //New version W/O recyclable items
        holder.setIsRecyclable(false);

        return holder;
    }

    @SuppressLint("NewApi")
    private void navigateToSelectedEvent(@NonNull UserEventDto userEventDto) {
        Intent intent = new Intent(context, UpdateActivity.class);
        intent.putExtra("id", String.valueOf(userEventDto.txtEventId()));
        intent.putExtra("title", (userEventDto.txtEventTitle()));
        intent.putExtra("location", userEventDto.txtEventLocation());
        intent.putExtra("input", userEventDto.txtNode());
        intent.putExtra("color", userEventDto.int_color_picker());
        intent.putExtra("avatar", userEventDto.int_avatar_picker());
        intent.putExtra("start_year", userEventDto.int_start_year());
        intent.putExtra("start_mouth", Integer.valueOf(userEventDto.byte_start_month()));
        intent.putExtra("start_day", Integer.valueOf(userEventDto.byte_start_day()));
        intent.putExtra("start_hour", Integer.valueOf(userEventDto.byte_start_hour()));
        intent.putExtra("start_minutes", Integer.valueOf(userEventDto.byte_start_minutes()));
        intent.putExtra("end_year", userEventDto.int_end_year());
        intent.putExtra("end_month", Integer.valueOf(userEventDto.byte_end_month()));
        intent.putExtra("end_day", Integer.valueOf(userEventDto.byte_end_day()));
        intent.putExtra("end_hour", Integer.valueOf(userEventDto.byte_end_hour()));
        intent.putExtra("end_minutes", Integer.valueOf(userEventDto.byte_end_minutes()));
        intent.putExtra("created_date", userEventDto.instant_created_date().toEpochMilli());
        intent.putExtra("modified_date", userEventDto.instant_modified_date().toEpochMilli());
        intent.putExtra("version", userEventDto.int_version());
        intent.putExtra("all_day", userEventDto.int_all_day());
        intent.putExtra("sound_notifications", userEventDto.int_sound_notifications());
        intent.putExtra("silent_notifications", userEventDto.int_silent_notifications());
        if (activity != null) {
            activity.startActivityForResult(intent, 1);
        } else {
            context.startActivity(intent);
        }
    }

    private void setUpActiveIconReminder(@NonNull MyViewHolder holder, @NonNull UserEventDto userEventDTO) {
        if (userEventDTO.int_all_day() == 1) {
            holder.allDayIcon.setVisibility(View.VISIBLE);
        } else {
            holder.allDayIcon.setVisibility(View.GONE);
        }

        if (userEventDTO.isSoundAlarmActive()) {
            holder.soundNotificationsIcon.setVisibility(View.VISIBLE);
        } else {
            holder.soundNotificationsIcon.setVisibility(View.GONE);
        }

        if (userEventDTO.isSilentNotificationActive()) {
            holder.silentNotificationIcon.setVisibility(View.VISIBLE);
        } else {
            holder.silentNotificationIcon.setVisibility(View.GONE);
        }
    }

    private int getCurrentBackgroundColor(int color) {
        return ColorUtil.getEventColorRes(color);
    }

    @Override
    public int getItemCount() {
        return userModelList.size();
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(@Nullable CharSequence constraint) {
                FilterResults filterResults = new FilterResults();
                if (constraint == null || constraint.length() == 0) {
                    filterResults.values = userModelListFiltered;
                    filterResults.count = userModelListFiltered.size();
                } else {
                    String search = constraint.toString().toLowerCase();
                    List<UserEventDto> userFilteredList = getUserEvents(search);
                    filterResults.values = userFilteredList;
                    filterResults.count = userFilteredList.size();
                }
                return filterResults;
            }

            @SuppressLint("NotifyDataSetChanged")
            @Override
            protected void publishResults(@Nullable CharSequence constraint, @NonNull FilterResults results) {
                try {
                    if (results.count > 0 && results.values instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<UserEventDto> castedList = (List<UserEventDto>) results.values;
                        userModelList = castedList;
                        notifyDataSetChanged();
                    }
                } catch (ClassCastException e) {
                    Log.d("Adapter", "publishResults: ClassCastException: " + e);
                } catch (Exception e) {
                    Log.d("Adapter", "publishResults: " + e);
                }
            }
        };
    }

    @NonNull
    private List<UserEventDto> getUserEvents(@NonNull String search) {
        List<UserEventDto> userFilteredList = new ArrayList<>();
        for (UserEventDto userEventDto : userModelListFiltered) {
            if (userEventDto.txtEventTitle().toLowerCase().contains(search) ||
                    userEventDto.txtNode().toLowerCase().contains(search) ||
                    userEventDto.txtEventLocation().toLowerCase().contains(search)) {
                userFilteredList.add(userEventDto);
            }
        }
        return userFilteredList;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateData(@NonNull List<UserEventDto> events) {
        this.userModelListFiltered = events;
        this.userModelList = events;
        notifyDataSetChanged();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        UserEventDto userEventDto = userModelList.get(position);
        //SetUp title and length dynamically based on cached max title length
        String title = userEventDto.txtEventTitle();

        if (title != null) {
            holder.txtEventTitle.setText(title);
        }
        //SetUp background color
        if (userEventDto.int_color_picker() != 0) {
            holder.cardViewEvent.setCardBackgroundColor(
                    ContextCompat.getColor(context, getCurrentBackgroundColor(userEventDto.int_color_picker()))
            );
        }
        //Show active reminder icon
        setUpActiveIconReminder(holder, userEventDto);
        holder.mainLayout.setOnClickListener(v -> navigateToSelectedEvent(userEventDto));
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView allDayIcon, soundNotificationsIcon, silentNotificationIcon;
        TextView txtEventTitle, txtNode; //txtEventId, txtEventLocation;
        LinearLayout mainLayout;
        CardView cardViewEvent;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            // txtEventId = itemView.findViewById(R.id.txtEventId);
            txtEventTitle = itemView.findViewById(R.id.txtEventTitle);
            // txtEventLocation = itemView.findViewById(R.id.txtEventLocation);
            txtNode = itemView.findViewById(R.id.txtNode);
            mainLayout = itemView.findViewById(R.id.mainLayout);
            cardViewEvent = itemView.findViewById(R.id.cardViewEvent);
            allDayIcon = itemView.findViewById(R.id.allDayIcon);
            soundNotificationsIcon = itemView.findViewById(R.id.soundNotificationsIcon);
            silentNotificationIcon = itemView.findViewById(R.id.silentNotificationIcon);
        }

    }

}
