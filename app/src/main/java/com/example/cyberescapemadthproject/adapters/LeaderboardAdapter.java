package com.example.cyberescapemadthproject.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.models.User;

import java.util.List;

/**
 * Adapter class for displaying local SQLite leaderboard user rankings in RecyclerView.
 */
public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder> {

    private final Context context;
    private final List<User> userList;
    private final long currentUserId;

    public LeaderboardAdapter(Context context, List<User> userList, long currentUserId) {
        this.context = context;
        this.userList = userList;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_leaderboard, parent, false);
        return new LeaderboardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int position) {
        User user = userList.get(position);
        int rank = position + 1;

        holder.tvRank.setText("#" + rank);
        holder.tvUserName.setText(user.getFullName());
        holder.tvUserLevel.setText("Level " + user.getCurrentLevel() + " Security Cadet");
        holder.tvUserXp.setText(user.getTotalXp() + " XP");

        // Highlight current user
        if (user.getUserId() == currentUserId) {
            holder.cardLeaderboard.setCardBackgroundColor(Color.parseColor("#111A2E"));
            holder.tvUserName.setTextColor(Color.parseColor("#00D4FF"));
        } else {
            holder.cardLeaderboard.setCardBackgroundColor(Color.parseColor("#1A243B"));
            holder.tvUserName.setTextColor(Color.parseColor("#FFFFFF"));
        }
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    static class LeaderboardViewHolder extends RecyclerView.ViewHolder {
        CardView cardLeaderboard;
        TextView tvRank, tvUserName, tvUserLevel, tvUserXp;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            cardLeaderboard = itemView.findViewById(R.id.cardLeaderboard);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserLevel = itemView.findViewById(R.id.tvUserLevel);
            tvUserXp = itemView.findViewById(R.id.tvUserXp);
        }
    }
}
