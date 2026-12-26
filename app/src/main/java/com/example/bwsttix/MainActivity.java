package com.example.bwsttix;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bwsttix.databinding.ActivityMainBinding;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RewardedAd rewardedAd;
    private boolean isLoadingRewarded = false;
    
    private char[][] board = new char[3][3];
    private boolean isPlayerTurn = true;
    private int scoreYou = 0;
    private int scoreBot = 0;
    private int scoreDraws = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        MobileAds.initialize(this, initializationStatus -> {});
        binding.adView.loadAd(new AdRequest.Builder().build());
        loadRewardedAd();

        resetBoard();
        setupBoardClicks();

        binding.btnHint.setOnClickListener(v -> showRewardedAdForReward("Hint Used! Best move suggested."));
        binding.btnUndo.setOnClickListener(v -> Toast.makeText(this, "Undo Last Move", Toast.LENGTH_SHORT).show());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void loadRewardedAd() {
        if (rewardedAd == null && !isLoadingRewarded) {
            isLoadingRewarded = true;
            RewardedAd.load(this, "ca-app-pub-3940256099942544/5224354917", new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(RewardedAd ad) {
                        rewardedAd = ad;
                        isLoadingRewarded = false;
                    }
                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        rewardedAd = null;
                        isLoadingRewarded = false;
                    }
                });
        }
    }

    private void showRewardedAdForReward(String rewardMessage) {
        if (rewardedAd != null) {
            rewardedAd.show(this, rewardItem -> {
                Toast.makeText(MainActivity.this, rewardMessage, Toast.LENGTH_SHORT).show();
                loadRewardedAd();
            });
        } else {
            Toast.makeText(this, rewardMessage + " (Test Reward Granted)", Toast.LENGTH_SHORT).show();
            loadRewardedAd();
        }
    }

    private void resetBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = '-';
            }
        }
        isPlayerTurn = true;
        updateBoardUI();
        binding.tvTurnStatus.setText("Your Turn (❌)");
    }

    private void updateBoardUI() {
        Button[][] buttons = {
            {binding.btn00, binding.btn01, binding.btn02},
            {binding.btn10, binding.btn11, binding.btn12},
            {binding.btn20, binding.btn21, binding.btn22}
        };
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText(board[i][j] == '-' ? "" : String.valueOf(board[i][j]));
            }
        }
    }

    private void setupBoardClicks() {
        Button[][] buttons = {
            {binding.btn00, binding.btn01, binding.btn02},
            {binding.btn10, binding.btn11, binding.btn12},
            {binding.btn20, binding.btn21, binding.btn22}
        };

        for (int i = 0; i < 3; i++) {
            final int row = i;
            for (int j = 0; j < 3; j++) {
                final int col = j;
                buttons[row][col].setOnClickListener(v -> {
                    if (board[row][col] == '-' && isPlayerTurn) {
                        board[row][col] = 'X';
                        updateBoardUI();
                        if (checkWin('X')) {
                            scoreYou++;
                            binding.tvScoreYou.setText(String.valueOf(scoreYou));
                            showAlert("You Won! 🎉");
                        } else if (isBoardFull()) {
                            scoreDraws++;
                            binding.tvScoreDraws.setText(String.valueOf(scoreDraws));
                            showAlert("It's a Draw! 🤝");
                        } else {
                            isPlayerTurn = false;
                            binding.tvTurnStatus.setText("Bot Turn (⭕)");
                            new Handler(Looper.getMainLooper()).postDelayed(this::botMove, 500);
                        }
                    }
                });
            }
        }
    }

    private void botMove() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == '-') {
                    board[i][j] = 'O';
                    updateBoardUI();
                    if (checkWin('O')) {
                        scoreBot++;
                        binding.tvScoreBot.setText(String.valueOf(scoreBot));
                        showAlert("Bot Won! 🤖");
                    } else if (isBoardFull()) {
                        scoreDraws++;
                        binding.tvScoreDraws.setText(String.valueOf(scoreDraws));
                        showAlert("It's a Draw! 🤝");
                    } else {
                        isPlayerTurn = true;
                        binding.tvTurnStatus.setText("Your Turn (❌)");
                    }
                    return;
                }
            }
        }
    }

    private boolean checkWin(char player) {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) return true;
            if (board[0][i] == player && board[1][i] == player && board[2][i] == player) return true;
        }
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) return true;
        return board[0][2] == player && board[1][1] == player && board[2][0] == player;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == '-') return false;
            }
        }
        return true;
    }

    private void showAlert(String message) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Game Over")
            .setMessage(message)
            .setPositiveButton("Play Again", (dialog, which) -> resetBoard())
            .setCancelable(false)
            .show();
    }
}
