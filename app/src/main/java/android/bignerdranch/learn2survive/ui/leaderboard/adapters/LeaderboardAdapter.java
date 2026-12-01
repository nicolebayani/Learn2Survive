package android.bignerdranch.learn2survive.ui.leaderboard.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import android.bignerdranch.learn2survive.R;
import android.bignerdranch.learn2survive.ui.leaderboard.models.LeaderboardEntry;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder> {
    private List<LeaderboardEntry> entries;

    public LeaderboardAdapter(List<LeaderboardEntry> entries) {
        this.entries = entries;
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leaderboard, parent, false);
        return new LeaderboardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int position) {
        LeaderboardEntry entry = entries.get(position);
        holder.bind(entry);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class LeaderboardViewHolder extends RecyclerView.ViewHolder {
        private TextView rankText;
        private TextView displayNameText;
        private TextView levelText;
        private TextView xpText;
        private TextView rankingScoreText;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            rankText = itemView.findViewById(R.id.rankText);
            displayNameText = itemView.findViewById(R.id.displayNameText);
            levelText = itemView.findViewById(R.id.levelText);
            xpText = itemView.findViewById(R.id.xpText);
            rankingScoreText = itemView.findViewById(R.id.rankingScoreText);
        }

        public void bind(LeaderboardEntry entry) {
            rankText.setText(String.valueOf(entry.getRank()));
            displayNameText.setText(entry.getDisplayName());
            levelText.setText("Level " + entry.getLevel());
            xpText.setText(entry.getXp() + " XP");
            rankingScoreText.setText("Score: " + entry.getRankingScore());
        }
    }
}
