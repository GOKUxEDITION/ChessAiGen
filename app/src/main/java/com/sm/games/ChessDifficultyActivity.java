package com.sm.games;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * সহজ ৩-ধাপের ডিফিকাল্টি বাছাই স্ক্রিন — Easy / Medium / Hard, কোনো সংখ্যাসূচক লেভেল নেই।
 */
public class ChessDifficultyActivity extends AppCompatActivity {

    private static final int EASY = 0, MEDIUM = 1, HARD = 2;
    private int selected = EASY;

    private LinearLayout cardEasy, cardMedium, cardHard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chess_difficulty);

        cardEasy = (LinearLayout) findViewById(R.id.cardEasy);
        cardMedium = (LinearLayout) findViewById(R.id.cardMedium);
        cardHard = (LinearLayout) findViewById(R.id.cardHard);
        TextView btnStartGame = (TextView) findViewById(R.id.btnStartGame);
        TextView btnBack = (TextView) findViewById(R.id.btnBack);

        cardEasy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { select(EASY); }
        });
        cardMedium.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { select(MEDIUM); }
        });
        cardHard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { select(HARD); }
        });

        btnStartGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ChessDifficultyActivity.this, ChessActivity.class);
                intent.putExtra("vsComputer", true);
                intent.putExtra("aiDepth", depthFor(selected));
                intent.putExtra("difficultyName", nameFor(selected));
                startActivity(intent);
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        select(EASY);
    }

    private void select(int which) {
        selected = which;
        cardEasy.setBackgroundResource(which == EASY ? R.drawable.difficulty_card_selected : R.drawable.difficulty_card_unselected);
        cardMedium.setBackgroundResource(which == MEDIUM ? R.drawable.difficulty_card_selected : R.drawable.difficulty_card_unselected);
        cardHard.setBackgroundResource(which == HARD ? R.drawable.difficulty_card_selected : R.drawable.difficulty_card_unselected);
    }

    private int depthFor(int which) {
        // আগে EASY/MEDIUM/HARD = 2/4/6 ছিলো — গভীর সার্চে বোর্ড-ক্লোনিং এর কারণে গেম আটকে
        // যাচ্ছিলো এবং AI ছিলো অনেক কঠিন। এখন ChessAI নিজেই সময়-সীমাবদ্ধ (কখনো আটকাবে না),
        // আর depth কমিয়ে + "loose margin" যোগ করে AI-কে সহজ/loose করা হয়েছে।
        if (which == EASY) return 1;
        if (which == MEDIUM) return 2;
        return 3; // HARD
    }

    private String nameFor(int which) {
        if (which == EASY) return "EASY";
        if (which == MEDIUM) return "MEDIUM";
        return "HARD";
    }
}
