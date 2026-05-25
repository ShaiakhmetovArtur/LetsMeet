package com.example.letsmeet;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    private List<Friend> friendsList;

    public FriendsAdapter(List<Friend> friendsList) {
        this.friendsList = friendsList;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friends, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friendsList.get(position);
        holder.avatarColor.setBackgroundTintList(ColorStateList.valueOf(friend.getAvatarColor()));
        holder.avatarColor.setText(new String(Character.toChars(friend.getName().codePointAt(0))));
        holder.nickname.setText(friend.getName());
        holder.phone.setText(friend.getPhone());
    }

    @Override
    public int getItemCount() {
        return friendsList.size();
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView avatarColor;
        TextView nickname;
        TextView phone;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarColor = itemView.findViewById(R.id.friend_avatar);
            nickname = itemView.findViewById(R.id.friend_nickname);
            phone = itemView.findViewById(R.id.friend_phone);
        }
    }
}
