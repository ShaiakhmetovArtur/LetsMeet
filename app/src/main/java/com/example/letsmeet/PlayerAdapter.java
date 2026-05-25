package com.example.letsmeet;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private final List<Player> playerList;

    public PlayerAdapter(List<Player> playerList) {
        this.playerList = playerList;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player, parent, false);
        return new PlayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        Player player = playerList.get(position);
        holder.playerName.setText(player.getName());
        holder.playerAvatar.setBackgroundTintList(ColorStateList.valueOf(player.getAvatarColor()));
        holder.playerAvatar.setText(new String(Character.toChars(player.getName().codePointAt(0))));
        holder.playerPhone.setText(player.getPhone());

        holder.actionButton.setOnCheckedChangeListener(null);

        // 2. Устанавливаем текущее состояние из модели данных
        holder.actionButton.setChecked(player.isChecked());

        // 3. Ставим новый слушатель, который сохраняет клик в модель
        holder.actionButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                player.setChecked(isChecked); // Сохраняем true/false прямо в элемент списка
            }
        });
    }

    public ArrayList<Player> getCheckedItems() {
        ArrayList<Player> checkedItems = new ArrayList<>();

        for (Player item : playerList) {
            if (item.isChecked()) { // Если true
                checkedItems.add(item); // Добавляем в список выбранных
            }
        }

        return checkedItems;
    }

    public boolean isAnyChecked() {
        for (Player item : playerList) {
            if (item.isChecked()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public static class PlayerViewHolder extends RecyclerView.ViewHolder {
        TextView playerAvatar;
        TextView playerName;
        TextView playerPhone;
        CheckBox actionButton;

        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            playerAvatar = itemView.findViewById(R.id.player_avatar);
            playerName = itemView.findViewById(R.id.player_nickname);
            playerPhone = itemView.findViewById(R.id.player_phone);
            actionButton = itemView.findViewById(R.id.player_action_button);
        }
    }
}
