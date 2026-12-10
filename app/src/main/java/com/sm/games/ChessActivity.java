package com.sm.games;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * পূর্ণাঙ্গ নিয়ম মেনে দাবা — মানুষ (সাদা) বনাম কম্পিউটার (কালো, Beginner Level)।
 * এই Activity-টা GameActivity/TileMatch সিস্টেম থেকে সম্পূর্ণ আলাদা ও স্বতন্ত্র —
 * পুরনো টাইল-ম্যাচ কোডের কিছুই এখানে বদলানো হয়নি।
 */
public class ChessActivity extends AppCompatActivity implements ChessBoardView.Listener {

    private ChessBoardView boardView;
    private TextView tvStatus;
    private ImageButton btnBack, btnRestart, btnUndo, btnHint;
    private View rowChessActions;
    private LinearLayout trayCapturedByWhite, trayCapturedByBlack;

    private static final int[] CAPTURE_ORDER = {
            ChessBoard.QUEEN, ChessBoard.ROOK, ChessBoard.BISHOP, ChessBoard.KNIGHT, ChessBoard.PAWN
    };
    private static final int[] CAPTURE_ICON_RES = new int[7];
    static {
        CAPTURE_ICON_RES[ChessBoard.QUEEN]  = R.drawable.ic_piece_queen;
        CAPTURE_ICON_RES[ChessBoard.ROOK]   = R.drawable.ic_piece_rook;
        CAPTURE_ICON_RES[ChessBoard.BISHOP] = R.drawable.ic_piece_bishop;
        CAPTURE_ICON_RES[ChessBoard.KNIGHT] = R.drawable.ic_piece_knight;
        CAPTURE_ICON_RES[ChessBoard.PAWN]   = R.drawable.ic_piece_pawn;
    }

    private int aiDepth = 2;
    private String difficultyName = "EASY";
    private boolean vsComputer = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chess);

        vsComputer = getIntent().getBooleanExtra("vsComputer", true);
        aiDepth = getIntent().getIntExtra("aiDepth", 2);
        difficultyName = getIntent().getStringExtra("difficultyName");
        if (difficultyName == null) difficultyName = "EASY";

        boardView = (ChessBoardView) findViewById(R.id.chessBoardView);
        tvStatus  = (TextView) findViewById(R.id.tvChessStatus);
        btnBack    = (ImageButton) findViewById(R.id.btnChessBack);
        btnRestart = (ImageButton) findViewById(R.id.btnChessRestart);
        btnUndo    = (ImageButton) findViewById(R.id.btnChessUndo);
        btnHint    = (ImageButton) findViewById(R.id.btnChessHint);
        rowChessActions = findViewById(R.id.rowChessActions);
        trayCapturedByWhite = (LinearLayout) findViewById(R.id.trayCapturedByWhite);
        trayCapturedByBlack = (LinearLayout) findViewById(R.id.trayCapturedByBlack);

        // ২ জন খেলোয়াড় (একই ডিভাইস) মোডে Undo ও Hint বাটন দুটোর দরকার নেই —
        // Undo করলে দুই পক্ষের চাল গুলিয়ে যায়, আর Hint শুধু AI-ভিত্তিক মোডের জন্য প্রাসঙ্গিক।
        if (!vsComputer && rowChessActions != null) {
            rowChessActions.setVisibility(View.GONE);
        }

        TextView tvLevel = (TextView) findViewById(R.id.tvChessLevel);
        if (tvLevel != null) {
            tvLevel.setText(vsComputer ? difficultyName : "2 PLAYERS \u2022 SAME DEVICE");
        }

        boardView.setListener(this);
        boardView.newGame(vsComputer, aiDepth);
        updateStatusText();

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmRestart(); }
        });

        btnUndo.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boardView.undoLastMove();
                updateStatusText();
            }
        });

        btnHint.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boardView.showHintForCurrentSide();
                Toast.makeText(ChessActivity.this, "The two gold-bordered squares show the suggested move", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmRestart() {
        new AlertDialog.Builder(this)
                .setTitle("Start a new game?")
                .setMessage("The current board progress will be lost.")
                .setPositiveButton("Yes, start", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        boardView.newGame(vsComputer, aiDepth);
                        updateStatusText();
                    }
                })
                .setNegativeButton("No, cancel", null)
                .show();
    }

    private void updateStatusText() {
        ChessBoard b = boardView.getBoard();
        if (b == null) return;
        boolean whiteTurn = b.whiteToMove;
        boolean inCheck = b.isKingInCheck(whiteTurn ? 1 : -1);
        String turnText;
        if (inCheck) {
            turnText = (whiteTurn ? "White" : "Black") + " is in check!";
        } else if (!vsComputer) {
            turnText = whiteTurn ? "White's move" : "Black's move";
        } else {
            turnText = whiteTurn ? "White's move" : "Black is thinking\u2026";
        }
        tvStatus.setText(turnText);
        refreshCapturedTrays();
    }

    /** বোর্ডের বর্তমান অবস্থা অনুযায়ী দুই পাশের ক্যাপচার-করা গুটির ট্রে রিফ্রেশ করে। */
    private void refreshCapturedTrays() {
        if (trayCapturedByWhite == null || trayCapturedByBlack == null) return;
        // সাদার ট্রে: কালোর যে গুটিগুলো হারিয়েছে (সাদা ক্যাপচার করেছে)
        populateTray(trayCapturedByWhite, boardView.getCapturedCounts(-1));
        // কালোর ট্রে: সাদার যে গুটিগুলো হারিয়েছে (কালো ক্যাপচার করেছে)
        populateTray(trayCapturedByBlack, boardView.getCapturedCounts(1));
    }

    private void populateTray(LinearLayout tray, int[] counts) {
        tray.removeAllViews();
        Resources res = getResources();
        float density = res.getDisplayMetrics().density;
        int iconSize = Math.round(18 * density);
        int margin = Math.round(2 * density);
        boolean any = false;
        for (int type : CAPTURE_ORDER) {
            for (int n = 0; n < counts[type]; n++) {
                ImageView iv = new ImageView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(iconSize, iconSize);
                lp.setMargins(margin, margin, margin, margin);
                iv.setLayoutParams(lp);
                iv.setImageResource(CAPTURE_ICON_RES[type]);
                iv.setColorFilter(0xFF8B5A10, PorterDuff.Mode.SRC_IN);
                tray.addView(iv);
                any = true;
            }
        }
        tray.setVisibility(any ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onHumanMoveMade() {
        updateStatusText();
    }

    @Override
    public void onNeedPromotionChoice(final int fromSquare, final int toSquare, final ChessBoardView.PromotionChooser chooser) {
        final String[] labels = {"Queen \u2655", "Rook \u2656", "Bishop \u2657", "Knight \u2658"};
        final int[] types = {ChessBoard.QUEEN, ChessBoard.ROOK, ChessBoard.BISHOP, ChessBoard.KNIGHT};
        new AlertDialog.Builder(this)
                .setTitle("Promote pawn")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        chooser.choose(types[which]);
                        updateStatusText();
                    }
                })
                .setCancelable(false)
                .show();
    }

    @Override
    public void onGameOver(final boolean whiteWins, final boolean isStalemate) {
        String title = isStalemate ? "Stalemate — Draw" : (whiteWins ? "Checkmate — White Wins!" : "Checkmate — Black Wins!");
        String msg = isStalemate ? "No legal moves but the king is not in check — the game is a draw." : "One side's king has been checkmated.";
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("Play again", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        boardView.newGame(vsComputer, aiDepth);
                        updateStatusText();
                    }
                })
                .setNegativeButton("Close", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) { finish(); }
                })
                .setCancelable(false)
                .show();
    }

    @Override
    public void onIllegalTapMessage() {
        // নীরবে উপেক্ষা করা হলো — সিলেকশন এমনিই বাতিল হয়ে যায়
    }

    @Override
    public void onBoardChanged() {
        updateStatusText();
    }
}
