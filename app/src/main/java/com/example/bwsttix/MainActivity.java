package com.example.bwsttix;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bwsttix.databinding.ActivityMainBinding;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private ActivityMainBinding binding;
    
    private RewardedAd rewardedAd;
    private boolean isLoadingRewarded = false;
    
    private char[][] board = new char[3][3];
    private boolean isPlayerTurn = true; // true = X (You), false = O (Bot)
    private int scoreYou = 0;
    private int scoreBot = 0;
    private int scoreDraws = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        MobileAds.initialize(this, initializationStatus -> {});
        AdRequest adRequest = new AdRequest.Builder().build();
        binding.adView.loadAd(adRequest);
        loadRewardedAd();

        resetBoard();
        setupBoardClicks();

        binding.btnHint.setOnClickListener(v -> showRewardedAdForReward("Hint Used! Center cell highlighted."));
        binding.btnUndo.setOnClickListener(v -> Toast.makeText(this, "Undo Last Move", Toast.LENGTH_SHORT).show());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void loadRewardedAd() {
        if (rewardedAd == null && !isLoadingRewarded) {
            isLoadingRewarded = true;
            AdRequest adRequest = new AdRequest.Builder().build();
            RewardedAd.load(this, "ca-app-pub-3940256099942544/5224354917", adRequest,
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

        for (int r = 0; r < 3; r++) {
            final int row = r;
            for (int c = 0; c < 3; c++) {
                final int col = c;
                buttons[row][col].setOnClickListener(v -> {
                    if (board[row][col] == '-' && isPlayerTurn) {
                        board[row][col] = 'X';
                        updateBoardUI();

                        if (checkWin('X')) {
                            scoreYou++;
                            updateScores();
                            showGameOverDialog("You Won! 🎉 Watch video to double rewards!");
                            return;
                        } else if (isBoardFull()) {
                            scoreDraws++;
                            updateScores();
                            showGameOverDialog("It's a Draw! 🤝 Watch video for bonus!");
                            return;
                        }

                        isPlayerTurn = false;
                        binding.tvTurnStatus.setText("Bot's Turn (⭕)");

                        new Handler(Looper.getMainLooper()).postDelayed(this::makeBotMove, 500);
                    }
                });
            }
        }
    }

    private void makeBotMove() {
        if (isBoardFull()) return;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == '-') {
                    board[i][j] = 'O';
                    updateBoardUI();

                    if (checkWin('O')) {
                        scoreBot++;
                        updateScores();
                        showGameOverDialog("Bot Won! 🤖 Watch video to retry!");
                        return;
                    } else if (isBoardFull()) {
                        scoreDraws++;
                        updateScores();
                        showGameOverDialog("It's a Draw! 🤝 Watch video for bonus!");
                        return;
                    }

                    isPlayerTurn = true;
                    binding.tvTurnStatus.setText("Your Turn (❌)");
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
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) return true;
        return false;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == '-') return false;
            }
        }
        return true;
    }

    private void updateScores() {
        binding.tvScoreYou.setText(String.valueOf(scoreYou));
        binding.tvScoreBot.setText(String.valueOf(scoreBot));
        binding.tvScoreDraw.setText(String.valueOf(scoreDraws));
    }

    private void showGameOverDialog(String message) {
        new AlertDialog.Builder(this)
            .setTitle("Game Over")
            .setMessage(message)
            .setPositiveButton("Play Again", (dialog, which) -> resetBoard())
            .setNeutralButton("Watch Ad 🎬", (dialog, which) -> showRewardedAdForReward("Bonus Reward Claimed!"))
            .setCancelable(false)
            .show();
    }
}
