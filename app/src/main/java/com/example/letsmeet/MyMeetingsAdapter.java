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

public class MyMeetingsAdapter extends RecyclerView.Adapter<MyMeetingsAdapter.MeetingViewHolder> {

    private final List<Meet> meetingList;
    private MyMeetingsAdapter.OnMeetingClickListener clickListener;

    // Интерфейс для обработки кликов на элемент списка
    public interface OnMeetingClickListener {
        void onMeetingClick(Meet meeting);
        void onMeetingLongClick(Meet meeting, int position);

    }

    // Конструктор адаптера
    public MyMeetingsAdapter(List<Meet> meetingList, MyMeetingsAdapter.OnMeetingClickListener clickListener) {
        this.meetingList = meetingList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public MyMeetingsAdapter.MeetingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_meeting, parent, false);
        return new MyMeetingsAdapter.MeetingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyMeetingsAdapter.MeetingViewHolder holder, int position) {
        Meet meeting = meetingList.get(position);

        // Привязываем обязательные текстовые данные
        holder.Name.setText(meeting.getName());
        holder.Address.setText(meeting.getAddress());
        holder.Time.setText(meeting.getTime());
        holder.Date.setText(meeting.getDate());

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onMeetingClick(meeting);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (clickListener != null && currentPosition != RecyclerView.NO_POSITION) {
                clickListener.onMeetingLongClick(meeting, currentPosition);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return meetingList != null ? meetingList.size() : 0;
    }

    // Класс ViewHolder для поиска и хранения ссылок на View элементы
    static class MeetingViewHolder extends RecyclerView.ViewHolder {
        TextView Name, Address, Time, Date;
        public MeetingViewHolder(@NonNull View itemView) {
            super(itemView);
            Name = itemView.findViewById(R.id.item_meeting_name);
            Address = itemView.findViewById(R.id.item_meeting_address);
            Time = itemView.findViewById(R.id.meeting_time);
            Date = itemView.findViewById(R.id.meeting_date);
        }
    }
}
