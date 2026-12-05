package com.example.cyberescapemadthproject.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.models.Badge;

import java.util.List;

/**
 * Adapter for displaying achievement badges in a grid layout.
 */
public class BadgeAdapter extends RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder> {

    private final Context context;
    private final List<Badge> badgeList;

    public BadgeAdapter(Context context, List<Badge> badgeList) {
        this.context = context;
        this.badgeList = badgeList;
    }

    @NonNull
    @Override
    public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_badge, parent, false);
        return new BadgeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
        Badge badge = badgeList.get(position);

        holder.tvBadgeName.setText(badge.getBadgeName());
        holder.tvBadgeDesc.setText(badge.getDescription());

        if (badge.isEarned()) {
            holder.tvBadgeStatus.setText("✓ UNLOCKED");
            holder.tvBadgeStatus.setTextColor(Color.parseColor("#22C55E"));
            holder.ivBadgeIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#00D4FF")));
            holder.cardBadge.setAlpha(1.0f);
        } else {
            holder.tvBadgeStatus.setText("🔒 LOCKED");
            holder.tvBadgeStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.ivBadgeIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#64748B")));
            holder.cardBadge.setAlpha(0.5f);
        }
    }

    @Override
    public int getItemCount() {
        return badgeList != null ? badgeList.size() : 0;
    }

    static class BadgeViewHolder extends RecyclerView.ViewHolder {
        CardView cardBadge;
        ImageView ivBadgeIcon;
        TextView tvBadgeName, tvBadgeDesc, tvBadgeStatus;

        public BadgeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardBadge = itemView.findViewById(R.id.cardBadge);
            ivBadgeIcon = itemView.findViewById(R.id.ivBadgeIcon);
            tvBadgeName = itemView.findViewById(R.id.tvBadgeName);
            tvBadgeDesc = itemView.findViewById(R.id.tvBadgeDesc);
            tvBadgeStatus = itemView.findViewById(R.id.tvBadgeStatus);
        }
    }
}
