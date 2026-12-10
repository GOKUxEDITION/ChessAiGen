package com.sm.games;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * দাবার একদম প্রথম স্ক্রিন — এখান থেকে বাছাই করা যাবে AI-এর বিরুদ্ধে খেলবেন, নাকি একই
 * মোবাইলে দুইজন সামনাসামনি বসে (Player vs Player, hotseat) খেলবেন।
 */
public class ChessModeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chess_mode);

        View btnVsAi = findViewById(R.id.btnVsAi);
        View btnTwoPlayer = findViewById(R.id.btnTwoPlayer);

        btnVsAi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ChessModeActivity.this, ChessDifficultyActivity.class));
            }
        });

        btnTwoPlayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ChessModeActivity.this, ChessActivity.class);
                intent.putExtra("vsComputer", false);
                startActivity(intent);
            }
        });
    }
}
