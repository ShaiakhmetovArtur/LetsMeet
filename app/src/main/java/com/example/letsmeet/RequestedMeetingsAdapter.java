package com.example.letsmeet;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestedMeetingsAdapter extends RecyclerView.Adapter<RequestedMeetingsAdapter.MeetingViewHolder> {

    private final List<Meet> meetingList;
    private OnMeetingClickListener clickListener;

    // Интерфейс для обработки кликов на элемент списка
    public interface OnMeetingClickListener {
        void onMeetingClick(Meet meeting);
        void onAcceptClick(Meet meeting, int position);
        void onDeclineClick(Meet meeting, int position);
    }

    // Конструктор адаптера
    public RequestedMeetingsAdapter(List<Meet> meetingList, OnMeetingClickListener clickListener) {
        this.meetingList = meetingList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public MeetingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_requested_meeting, parent, false);
        return new MeetingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MeetingViewHolder holder, int position) {
        Meet meeting = meetingList.get(position);

        // Привязываем обязательные текстовые данные
        holder.Name.setText(meeting.getName());
        holder.Address.setText(meeting.getAddress());
        holder.Time.setText(meeting.getTime());
        holder.Date.setText(meeting.getDate());
        holder.Nickname.setText(meeting.getCreatorNickname());
        holder.avatarColor.setBackgroundTintList(ColorStateList.valueOf(meeting.getCreatorAvatar()));
        holder.avatarColor.setText(new String(Character.toChars(meeting.getCreatorNickname().codePointAt(0))));

        holder.Decline.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (clickListener != null && currentPosition != RecyclerView.NO_POSITION) {
                clickListener.onDeclineClick(meeting, currentPosition);
            }
        });

        holder.Agree.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (clickListener != null && currentPosition != RecyclerView.NO_POSITION) {
                clickListener.onAcceptClick(meeting, currentPosition);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onMeetingClick(meeting);
            }
        });
    }

    @Override
    public int getItemCount() {
        return meetingList != null ? meetingList.size() : 0;
    }

    // Класс ViewHolder для поиска и хранения ссылок на View элементы
    static class MeetingViewHolder extends RecyclerView.ViewHolder {
        TextView Name, Address, avatarColor, Nickname, Time, Date;
        Button Decline, Agree;

        public MeetingViewHolder(@NonNull View itemView) {
            super(itemView);
            Name = itemView.findViewById(R.id.item_meeting_name);
            Address = itemView.findViewById(R.id.item_meeting_address);
            avatarColor = itemView.findViewById(R.id.meeting_friend_avatar);
            Nickname = itemView.findViewById(R.id.meeting_friend_nickname);
            Time = itemView.findViewById(R.id.meeting_time);
            Date = itemView.findViewById(R.id.meeting_date);

            Decline = itemView.findViewById(R.id.button_decline);
            Agree = itemView.findViewById(R.id.button_agree);
        }
    }
}
