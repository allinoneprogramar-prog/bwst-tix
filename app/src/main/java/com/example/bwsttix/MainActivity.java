package com.example.bwsttix;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private GridLayout gameGrid;
    private TextView tvScoreX, tvScoreO, tvScoreDraws, tvStatus, tvLabelO;
    private TextView btnModeClassic, btnModeInfinity, btnMode5, btnMode6;
    private TextView btnVsBot, btnVsPlayer, btnEasy, btnMedium, btnHard;

    private int boardSize = 3;
    private int winLen = 3;
    private boolean infinityMode = false;
    private boolean vsBot = true;
    private int difficulty = 0; // 0=Easy, 1=Medium, 2=Hard
    private boolean gameOver = false;
    private String currentPlayer = "X";
    private int scoreX = 0, scoreO = 0, scoreDraws = 0;
    private String[] board;
    private TextView[] cells;
    private final Deque<Integer> moveHistory = new ArrayDeque<>();
    private final Deque<Integer> xQueue = new ArrayDeque<>();
    private final Deque<Integer> oQueue = new ArrayDeque<>();
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.rootContainer);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int pad = dp(12);
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return insets;
        });

        gameGrid = findViewById(R.id.gameGrid);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvScoreDraws = findViewById(R.id.tvScoreDraws);
        tvStatus = findViewById(R.id.tvStatus);
        tvLabelO = findViewById(R.id.tvLabelO);

        btnModeClassic = findViewById(R.id.btnModeClassic);
        btnModeInfinity = findViewById(R.id.btnModeInfinity);
        btnMode5 = findViewById(R.id.btnMode5);
        btnMode6 = findViewById(R.id.btnMode6);
        btnVsBot = findViewById(R.id.btnVsBot);
        btnVsPlayer = findViewById(R.id.btnVsPlayer);
        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);

        btnModeClassic.setOnClickListener(v -> setMode(3, 3, false));
        btnModeInfinity.setOnClickListener(v -> setMode(3, 3, true));
        btnMode5.setOnClickListener(v -> setMode(5, 4, false));
        btnMode6.setOnClickListener(v -> setMode(6, 4, false));

        btnVsBot.setOnClickListener(v -> {
            vsBot = true;
            tvLabelO.setText("Bot");
            refreshToggles();
            resetBoard();
        });
        btnVsPlayer.setOnClickListener(v -> {
            vsBot = false;
            tvLabelO.setText("P2");
            refreshToggles();
            resetBoard();
        });

        btnEasy.setOnClickListener(v -> { difficulty = 0; refreshToggles(); });
        btnMedium.setOnClickListener(v -> { difficulty = 1; refreshToggles(); });
        btnHard.setOnClickListener(v -> { difficulty = 2; refreshToggles(); });

        findViewById(R.id.btnHint).setOnClickListener(v -> showHint());
        findViewById(R.id.btnUndo).setOnClickListener(v -> undoMove());
        findViewById(R.id.btnTheme).setOnClickListener(v ->
            Toast.makeText(this, "Edit res/drawable & colors.xml to swap theme", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.btnReset).setOnClickListener(v -> resetBoard());

        setMode(3, 3, false);
    }

    private void setMode(int size, int needed, boolean infinity) {
        boardSize = size;
        winLen = needed;
        infinityMode = infinity;
        btnModeClassic.setBackgroundResource(size == 3 && !infinity ? R.drawable.bg_mode_active : R.drawable.bg_mode_inactive);
        btnModeInfinity.setBackgroundResource(infinity ? R.drawable.bg_mode_active : R.drawable.bg_mode_inactive);
        btnMode5.setBackgroundResource(size == 5 ? R.drawable.bg_mode_active : R.drawable.bg_mode_inactive);
        btnMode6.setBackgroundResource(size == 6 ? R.drawable.bg_mode_active : R.drawable.bg_mode_inactive);
        refreshToggles();
        resetBoard();
    }

    private void refreshToggles() {
        btnVsBot.setBackgroundResource(vsBot ? R.drawable.bg_toggle_cyan : android.R.color.transparent);
        btnVsBot.setTextColor(vsBot ? Color.parseColor("#09131C") : ContextCompat.getColor(this, R.color.text_light));
        btnVsPlayer.setBackgroundResource(!vsBot ? R.drawable.bg_toggle_cyan : android.R.color.transparent);
        btnVsPlayer.setTextColor(!vsBot ? Color.parseColor("#09131C") : ContextCompat.getColor(this, R.color.text_light));

        btnEasy.setBackgroundResource(difficulty == 0 ? R.drawable.bg_toggle_green : android.R.color.transparent);
        btnEasy.setTextColor(difficulty == 0 ? Color.parseColor("#091A10") : ContextCompat.getColor(this, R.color.text_light));
        btnMedium.setBackgroundResource(difficulty == 1 ? R.drawable.bg_toggle_green : android.R.color.transparent);
        btnMedium.setTextColor(difficulty == 1 ? Color.parseColor("#091A10") : ContextCompat.getColor(this, R.color.text_light));
        btnHard.setBackgroundResource(difficulty == 2 ? R.drawable.bg_toggle_green : android.R.color.transparent);
        btnHard.setTextColor(difficulty == 2 ? Color.parseColor("#091A10") : ContextCompat.getColor(this, R.color.text_light));
    }

    private void resetBoard() {
        handler.removeCallbacksAndMessages(null);
        int total = boardSize * boardSize;
        board = new String[total];
        cells = new TextView[total];
        moveHistory.clear();
        xQueue.clear();
        oQueue.clear();
        gameOver = false;
        currentPlayer = "X";

        gameGrid.removeAllViews();
        gameGrid.setRowCount(boardSize);
        gameGrid.setColumnCount(boardSize);

        int textSp = boardSize == 3 ? 42 : (boardSize == 5 ? 24 : 20);
        int gap = dp(boardSize == 3 ? 5 : 3);
        for (int i = 0; i < total; i++) {
            final int idx = i;
            board[i] = "";
            TextView tv = new TextView(this);
            tv.setBackgroundResource(R.drawable.bg_cell_glow);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
            tv.setTypeface(null, Typeface.BOLD);
            tv.setOnClickListener(v -> onCellClick(idx));

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.rowSpec = GridLayout.spec(i / boardSize, 1f);
            lp.columnSpec = GridLayout.spec(i % boardSize, 1f);
            lp.width = 0;
            lp.height = 0;
            lp.setMargins(gap, gap, gap, gap);
            tv.setLayoutParams(lp);
            cells[i] = tv;
            gameGrid.addView(tv);
        }
        tvStatus.setText("Your turn (X)" + (infinityMode ? " • Infinity Mode" : ""));
    }

    private void onCellClick(int idx) {
        if (gameOver || !board[idx].isEmpty()) return;
        placeMove(idx, currentPlayer);
        if (!gameOver && vsBot && "O".equals(currentPlayer)) {
            tvStatus.setText("Bot thinking...");
            handler.postDelayed(this::makeBotMove, 260);
        }
    }

    private void placeMove(int idx, String player) {
        if (infinityMode) {
            Deque<Integer> q = "X".equals(player) ? xQueue : oQueue;
            if (q.size() >= 3) {
                int old = q.pollFirst();
                board[old] = "";
                cells[old].setText("");
                cells[old].setAlpha(1f);
            }
            q.addLast(idx);
        }
        board[idx] = player;
        moveHistory.push(idx);
        TextView cell = cells[idx];
        cell.setText(player);
        cell.setTextColor(ContextCompat.getColor(this, "X".equals(player) ? R.color.primary : R.color.secondary));
        cell.setAlpha(1f);

        if (infinityMode) {
            Deque<Integer> q = "X".equals(player) ? xQueue : oQueue;
            if (q.size() == 3) {
                cells[q.peekFirst()].setAlpha(0.45f);
            }
        }

        int[] win = checkWinner(player);
        if (win != null) {
            gameOver = true;
            for (int wi : win) {
                cells[wi].setBackgroundResource("X".equals(player) ? R.drawable.bg_score_card_x : R.drawable.bg_score_card_o);
            }
            if ("X".equals(player)) {
                scoreX++;
                tvScoreX.setText(String.valueOf(scoreX));
                tvStatus.setText("X Wins! Tap Reset to play again.");
            } else {
                scoreO++;
                tvScoreO.setText(String.valueOf(scoreO));
                tvStatus.setText((vsBot ? "Bot" : "O") + " Wins! Tap Reset to play again.");
            }
            return;
        }

        if (isFull()) {
            gameOver = true;
            scoreDraws++;
            tvScoreDraws.setText(String.valueOf(scoreDraws));
            tvStatus.setText("It's a Draw! Tap Reset to replay.");
            return;
        }

        currentPlayer = "X".equals(player) ? "O" : "X";
        tvStatus.setText("Turn: " + currentPlayer);
    }

    private void makeBotMove() {
        if (gameOver) return;
        int move = pickBestMove("O");
        if (move >= 0) placeMove(move, "O");
    }

    private int pickBestMove(String ai) {
        String opp = "X".equals(ai) ? "O" : "X";
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < board.length; i++) if (board[i].isEmpty()) empty.add(i);
        if (empty.isEmpty()) return -1;

        if (difficulty == 0 && random.nextFloat() < 0.6f) {
            return empty.get(random.nextInt(empty.size()));
        }
        for (int i : empty) {
            board[i] = ai;
            boolean wins = checkWinner(ai) != null;
            board[i] = "";
            if (wins) return i;
        }
        for (int i : empty) {
            board[i] = opp;
            boolean blocks = checkWinner(opp) != null;
            board[i] = "";
            if (blocks) return i;
        }
        if (boardSize == 3 && board[4].isEmpty()) return 4;
        return empty.get(random.nextInt(empty.size()));
    }

    private void showHint() {
        if (gameOver) return;
        int hint = pickBestMove(currentPlayer);
        if (hint >= 0) {
            cells[hint].setBackgroundResource(R.drawable.bg_btn_hint);
            tvStatus.setText("Hint highlighted for " + currentPlayer + "!");
            handler.postDelayed(() -> {
                if (hint < cells.length) cells[hint].setBackgroundResource(R.drawable.bg_cell_glow);
            }, 900);
        }
    }

    private void undoMove() {
        if (moveHistory.isEmpty() || infinityMode) return;
        int steps = vsBot && moveHistory.size() >= 2 && !gameOver ? 2 : 1;
        for (int s = 0; s < steps && !moveHistory.isEmpty(); s++) {
            int idx = moveHistory.pop();
            board[idx] = "";
            cells[idx].setText("");
            cells[idx].setBackgroundResource(R.drawable.bg_cell_glow);
        }
        gameOver = false;
        currentPlayer = "X";
        tvStatus.setText("Move undone • Turn: X");
    }

    private boolean isFull() {
        for (String s : board) if (s.isEmpty()) return false;
        return true;
    }

    private int[] checkWinner(String p) {
        int[][] dirs = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                if (!p.equals(board[r * boardSize + c])) continue;
                for (int[] d : dirs) {
                    int[] line = new int[winLen];
                    boolean ok = true;
                    for (int k = 0; k < winLen; k++) {
                        int nr = r + d[0] * k;
                        int nc = c + d[1] * k;
                        if (nr < 0 || nc < 0 || nr >= boardSize || nc >= boardSize ||
                            !p.equals(board[nr * boardSize + nc])) {
                            ok = false;
                            break;
                        }
                        line[k] = nr * boardSize + nc;
                    }
                    if (ok) return line;
                }
            }
        }
        return null;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()
        ));
    }
}