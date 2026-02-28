package com.example.miniwordle;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private final String secretWord = "TEST";
    private int attemptsLeft = 6;
    private LinearLayout historyContainer;
    private TextView tvAttempts, tvResult;
    private EditText etGuess;
    private Button btnCheck, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        historyContainer = findViewById(R.id.historyContainer);
        tvAttempts = findViewById(R.id.tvAttempts);
        tvResult = findViewById(R.id.tvResult);
        etGuess = findViewById(R.id.etGuess);
        btnCheck = findViewById(R.id.btnCheck);
        btnReset = findViewById(R.id.btnReset);

        btnCheck.setOnClickListener(v -> {
            String userGuess = etGuess.getText().toString().toUpperCase();
            if (userGuess.length() < 4) {
                tvResult.setText("Must be 4 letters!");
                return;
            }

            addWordToHistory(userGuess);
            attemptsLeft--;
            tvAttempts.setText("Attempts left: " + attemptsLeft);

            if (userGuess.equals(secretWord)) {
                endGame(true);
            } else if (attemptsLeft == 0) {
                endGame(false);
            } else {
                tvResult.setText("Wrong guess!");
                etGuess.setText("");
            }
        });

        btnReset.setOnClickListener(v -> resetGame());
    }

    private void addWordToHistory(String guess) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, 5, 0, 5);

        int[] colors = new int[4];
        boolean[] secretUsed = new boolean[4];
        boolean[] guessUsed = new boolean[4];

        // 1. Mark Green boxes
        for (int i = 0; i < 4; i++) {
            if (guess.charAt(i) == secretWord.charAt(i)) {
                colors[i] = Color.parseColor("#6AAA64");
                secretUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        // 2. Mark Yellow and Grey boxes
        for (int i = 0; i < 4; i++) {
            if (!guessUsed[i]) {
                boolean foundYellow = false;
                for (int j = 0; j < 4; j++) {
                    if (!secretUsed[j] && guess.charAt(i) == secretWord.charAt(j)) {
                        colors[i] = Color.parseColor("#C9B458");
                        secretUsed[j] = true;
                        foundYellow = true;
                        break;
                    }
                }
                if (!foundYellow) {
                    colors[i] = Color.parseColor("#787C7E");
                }
            }
        }

        // 3. Create Views
        for (int i = 0; i < 4; i++) {
            TextView box = new TextView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(150, 150);
            params.setMargins(5, 5, 5, 5);
            box.setLayoutParams(params);
            box.setGravity(Gravity.CENTER);
            box.setTextSize(30);
            box.setTextColor(Color.WHITE);
            box.setText(String.valueOf(guess.charAt(i)));
            box.setBackgroundColor(colors[i]);
            row.addView(box);
        }
        historyContainer.addView(row, 0);
    }

    private void endGame(boolean won) {
        btnCheck.setEnabled(false);
        btnReset.setVisibility(View.VISIBLE);
        if (won) {
            tvResult.setText("VICTORY! 🎉");
            tvResult.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            tvResult.setText("GAME OVER. Word was: " + secretWord);
            tvResult.setTextColor(Color.RED);
        }
    }

    private void resetGame() {
        attemptsLeft = 6;
        historyContainer.removeAllViews();
        tvAttempts.setText("Attempts left: 6");
        tvResult.setText("");
        etGuess.setText("");
        btnCheck.setEnabled(true);
        btnReset.setVisibility(View.GONE);
    }
}