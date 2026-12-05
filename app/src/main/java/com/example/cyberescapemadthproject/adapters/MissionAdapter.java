package com.example.cyberescapemadthproject.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.activities.MissionInstructionsActivity;
import com.example.cyberescapemadthproject.models.Mission;

import java.util.List;

/**
 * Adapter class for displaying virtual escape room missions in RecyclerView.
 */
public class MissionAdapter extends RecyclerView.Adapter<MissionAdapter.MissionViewHolder> {

    private final Context context;
    private final List<Mission> missionList;

    public MissionAdapter(Context context, List<Mission> missionList) {
        this.context = context;
        this.missionList = missionList;
    }

    @NonNull
    @Override
    public MissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mission, parent, false);
        return new MissionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MissionViewHolder holder, int position) {
        Mission mission = missionList.get(position);

        holder.tvMissionTitle.setText(mission.getTitle());
        holder.tvMissionDescription.setText(mission.getDescription());
        holder.tvMissionDifficulty.setText("DIFFICULTY: " + mission.getDifficulty().toUpperCase());
        holder.tvMissionReward.setText("+" + mission.getXpReward() + " XP Reward");

        if (mission.isCompleted()) {
            holder.tvMissionStatus.setText("✓ COMPLETED");
            holder.tvMissionStatus.setTextColor(Color.parseColor("#22C55E"));
            holder.cardMission.setAlpha(1.0f);
        } else if (mission.isUnlocked()) {
            holder.tvMissionStatus.setText("UNLOCKED");
            holder.tvMissionStatus.setTextColor(Color.parseColor("#00D4FF"));
            holder.cardMission.setAlpha(1.0f);
        } else {
            holder.tvMissionStatus.setText("🔒 LOCKED");
            holder.tvMissionStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.cardMission.setAlpha(0.5f);
        }

        holder.itemView.setOnClickListener(v -> {
            if (mission.isUnlocked()) {
                Intent intent = new Intent(context, MissionInstructionsActivity.class);
                intent.putExtra("MISSION_ID", mission.getMissionId());
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Complete previous missions to unlock!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return missionList != null ? missionList.size() : 0;
    }

    static class MissionViewHolder extends RecyclerView.ViewHolder {
        CardView cardMission;
        TextView tvMissionDifficulty, tvMissionStatus, tvMissionTitle, tvMissionDescription, tvMissionReward;

        public MissionViewHolder(@NonNull View itemView) {
            super(itemView);
            cardMission = itemView.findViewById(R.id.cardMission);
            tvMissionDifficulty = itemView.findViewById(R.id.tvMissionDifficulty);
            tvMissionStatus = itemView.findViewById(R.id.tvMissionStatus);
            tvMissionTitle = itemView.findViewById(R.id.tvMissionTitle);
            tvMissionDescription = itemView.findViewById(R.id.tvMissionDescription);
            tvMissionReward = itemView.findViewById(R.id.tvMissionReward);
        }
    }
}
