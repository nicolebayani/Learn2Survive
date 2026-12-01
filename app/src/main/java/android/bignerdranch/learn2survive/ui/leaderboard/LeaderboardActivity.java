package android.bignerdranch.learn2survive.ui.leaderboard;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import android.bignerdranch.learn2survive.R;
import android.bignerdranch.learn2survive.domain.model.User;
import android.bignerdranch.learn2survive.ui.leaderboard.adapters.LeaderboardAdapter;
import android.bignerdranch.learn2survive.ui.leaderboard.models.LeaderboardEntry;

public class LeaderboardActivity extends AppCompatActivity {
    private RecyclerView leaderboardRecyclerView;
    private LeaderboardAdapter leaderboardAdapter;
    private List<LeaderboardEntry> leaderboardEntries;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        firestore = FirebaseFirestore.getInstance();
        leaderboardEntries = new ArrayList<>();

        initViews();
        loadLeaderboardData();
    }

    private void initViews() {
        leaderboardRecyclerView = findViewById(R.id.leaderboardRecyclerView);
        leaderboardRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        leaderboardAdapter = new LeaderboardAdapter(leaderboardEntries);
        leaderboardRecyclerView.setAdapter(leaderboardAdapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Leaderboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadLeaderboardData() {
        firestore.collection("users")
                .orderBy("level", Query.Direction.DESCENDING)
                .orderBy("currentXP", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    leaderboardEntries.clear();
                    int rank = 1;
                    for (com.google.firebase.firestore.DocumentSnapshot document : queryDocumentSnapshots) {
                        User user = document.toObject(User.class);
                        if (user != null && user.getFullName() != null) {
                            int rankingScore = calculateRankingScore(user);
                            LeaderboardEntry entry = new LeaderboardEntry(
                                    rank,
                                    user.getFullName(),
                                    user.getLevel(),
                                    user.getCurrentXP(),
                                    rankingScore
                            );
                            leaderboardEntries.add(entry);
                            rank++;
                        }
                    }
                    leaderboardAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load leaderboard: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private int calculateRankingScore(User user) {
        // Ranking score is based on level (weight 10) and XP (weight 1)
        // This rewards both progress and skill
        return (user.getLevel() * 10) + user.getCurrentXP();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
