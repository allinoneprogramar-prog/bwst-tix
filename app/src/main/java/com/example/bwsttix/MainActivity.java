package com.example.bwsttix;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
    private int rewardCoins = 1250;
    private int ticketsBooked = 14;
    private RewardedAd rewardedAd;
    private boolean isLoadingRewarded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Mobile Ads SDK
        MobileAds.initialize(this, initializationStatus -> {});

        // Load Banner Ad
        AdRequest adRequest = new AdRequest.Builder().build();
        binding.adView.loadAd(adRequest);

        // Load Rewarded Ad
        loadRewardedAd();

        updateUI();

        binding.actionButton.setOnClickListener(v -> {
            rewardCoins += 50;
            updateUI();
            Toast.makeText(this, "Daily Bonus Claimed! +50 Coins", Toast.LENGTH_SHORT).show();
        });

        binding.rewardButton.setOnClickListener(v -> {
            if (rewardedAd != null) {
                rewardedAd.show(this, rewardItem -> {
                    int rewardAmount = rewardItem.getAmount();
                    rewardCoins += (rewardAmount > 0 ? rewardAmount : 100);
                    updateUI();
                    Toast.makeText(this, "Earned +100 Tix Coins!", Toast.LENGTH_SHORT).show();
                    loadRewardedAd();
                });
            } else {
                Toast.makeText(this, "Rewarded ad is loading. Simulating instant reward!", Toast.LENGTH_SHORT).show();
                rewardCoins += 100;
                updateUI();
                if (!isLoadingRewarded) {
                    loadRewardedAd();
                }
            }
        });

        binding.bookTicketButton.setOnClickListener(v -> {
            if (rewardCoins >= 250) {
                rewardCoins -= 250;
                ticketsBooked++;
                updateUI();
                Toast.makeText(this, "VIP Ticket Booked Successfully! 🎉", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Insufficient Tix Coins! Watch Ad to earn more.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        binding.statusText.setText(rewardCoins + " Coins");
        binding.ticketCountText.setText(ticketsBooked + " Tix");
    }

    private void loadRewardedAd() {
        if (isLoadingRewarded) return;
        isLoadingRewarded = true;
        AdRequest request = new AdRequest.Builder().build();
        RewardedAd.load(this, "ca-app-pub-3940256099942544/5224354917", request,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        rewardedAd = ad;
                        isLoadingRewarded = false;
                        Log.d(TAG, "Rewarded Ad loaded successfully.");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        rewardedAd = null;
                        isLoadingRewarded = false;
                        Log.d(TAG, "Rewarded Ad failed to load: " + loadAdError.getMessage());
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding.adView != null) {
            binding.adView.resume();
        }
    }

    @Override
    protected void onPause() {
        if (binding.adView != null) {
            binding.adView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (binding.adView != null) {
            binding.adView.destroy();
        }
        super.onDestroy();
    }
}
