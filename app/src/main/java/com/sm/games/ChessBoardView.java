package com.sm.games;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * ৮x৮ দাবার বোর্ড আঁকে ও স্পর্শ (tap-to-move) হ্যান্ডল করে।
 * মানুষ সবসময় সাদা (নিচে), AI কালো (উপরে) খেলে।
 */
public class ChessBoardView extends View {

    public interface Listener {
        void onHumanMoveMade();
        void onNeedPromotionChoice(int fromSquare, int toSquare, PromotionChooser chooser);
        void onGameOver(boolean whiteWins, boolean isStalemate);
        void onIllegalTapMessage();
        void onBoardChanged();
    }

    public interface PromotionChooser {
        void choose(int pieceType); // ChessBoard.QUEEN / ROOK / BISHOP / KNIGHT
    }

    // গুটিগুলো এখন ইউনিকোড ফন্ট-গ্লিফ দিয়ে না এঁকে, আসল ভেক্টর আইকন (res/drawable/ic_piece_*.xml)
    // দিয়ে আঁকা হয় — এতে প্রতিটি গুটির shape স্পষ্ট, ডিভাইস/ফন্ট নির্বিশেষে একই রকম দেখায়।
    private static final int[] PIECE_ICON_RES = new int[7];
    static {
        PIECE_ICON_RES[ChessBoard.KING]   = R.drawable.ic_piece_king;
        PIECE_ICON_RES[ChessBoard.QUEEN]  = R.drawable.ic_piece_queen;
        PIECE_ICON_RES[ChessBoard.ROOK]   = R.drawable.ic_piece_rook;
        PIECE_ICON_RES[ChessBoard.BISHOP] = R.drawable.ic_piece_bishop;
        PIECE_ICON_RES[ChessBoard.KNIGHT] = R.drawable.ic_piece_knight;
        PIECE_ICON_RES[ChessBoard.PAWN]   = R.drawable.ic_piece_pawn;
    }

    // পিস-টাইপ (1-6) অনুযায়ী মূল (আনটিন্টেড) ভেক্টর ড্রয়েবল ক্যাশ
    private final Drawable[] pieceDrawables = new Drawable[7];
    // সাদা/কালো + সাইজ অনুযায়ী রেন্ডার-করা গ্লসি বিটম্যাপ ক্যাশ, রিসাইজ হলে খালি করে দেওয়া হয়
    private final Bitmap[] whitePieceBitmaps = new Bitmap[7];
    private final Bitmap[] blackPieceBitmaps = new Bitmap[7];
    private int pieceBitmapSize = -1;

    private ChessBoard board;
    private Listener listener;
    private ChessAI ai;
    private boolean humanIsWhite = true;
    private boolean vsComputer = true;
    private boolean inputLocked = false;

    private int selectedSquare = -1;
    private List<ChessMove> selectedMoves = new ArrayList<ChessMove>();
    private int hintFrom = -1, hintTo = -1;

    private float cellSize;
    private float boardMargin;
    private final Paint lightPaint = new Paint();
    private final Paint darkPaint = new Paint();
    private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lastMovePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pieceShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frameEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frameShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captureRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ChessBoardView(Context context) { super(context); init(); }
    public ChessBoardView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        lightPaint.setColor(0xFFF0D9B5);
        darkPaint.setColor(0xFFB58863);
        highlightPaint.setColor(0x805AD68A);
        lastMovePaint.setColor(0x55F6C948);
        dotPaint.setColor(0x992FAE66);
        dotPaint.setStyle(Paint.Style.FILL);
        checkPaint.setColor(0x99E2543A);
        hintPaint.setColor(0xFFF6C948);
        captureRingPaint.setStyle(Paint.Style.STROKE);
        captureRingPaint.setStrokeWidth(5f);
        captureRingPaint.setColor(0x99E2543A);
        hintPaint.setStyle(Paint.Style.STROKE);
        hintPaint.setStrokeWidth(6f);

        pieceShadowPaint.setColor(0x402A2010);
        pieceShadowPaint.setStyle(Paint.Style.FILL);

        // কাঠের ফ্রেম — বোর্ডটাকে একটা "রিয়েল চেস সেট"-এর মতো দেখাতে চারপাশে বর্ডার আঁকা হয়
        framePaint.setColor(0xFF3D2512); // wood_dark
        framePaint.setStyle(Paint.Style.FILL);
        frameEdgePaint.setColor(0xFFC68F1F); // felt_gold_dark
        frameEdgePaint.setStyle(Paint.Style.STROKE);
        frameEdgePaint.setStrokeWidth(2.5f);
        frameShadowPaint.setColor(0x552A1809);
        frameShadowPaint.setStyle(Paint.Style.FILL);

        labelPaint.setColor(0xFFE8C878);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);

        loadPieceDrawables();
    }

    @SuppressWarnings("deprecation")
    private void loadPieceDrawables() {
        for (int type = ChessBoard.PAWN; type <= ChessBoard.KING; type++) {
            pieceDrawables[type] = getResources().getDrawable(PIECE_ICON_RES[type]).mutate();
        }
    }

    public void setListener(Listener l) { this.listener = l; }

    public void newGame(boolean vsComputer, int aiDepth) {
        this.vsComputer = vsComputer;
        this.board = new ChessBoard();
        board.setupInitial();
        this.ai = new ChessAI(aiDepth);
        selectedSquare = -1;
        selectedMoves.clear();
        hintFrom = hintTo = -1;
        inputLocked = false;
        invalidate();
    }

    public ChessBoard getBoard() { return board; }
    public boolean isInputLocked() { return inputLocked; }

    /** নির্দিষ্ট রঙের (1=সাদা, -1=কালো) কতগুলো গুটি ক্যাপচার হয়ে গেছে তা ফেরত দেয়, UI ট্রে দেখানোর জন্য। */
    public int[] getCapturedCounts(int color) {
        return board == null ? new int[7] : board.capturedCounts(color);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(w, h);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        int size = Math.min(w, h);
        // মোট আকারের প্রায় ৭% কাঠের ফ্রেম + কোঅর্ডিনেট লেবেলের জন্য চারপাশে রাখা হয়
        boardMargin = size * 0.07f;
        cellSize = (size - boardMargin * 2f) / 8f;
        labelPaint.setTextSize(Math.max(18f, boardMargin * 0.5f));
        // সাইজ বদলালে আগের রেজোলিউশনের ক্যাশ করা গুটি-বিটম্যাপ আর কাজে লাগবে না
        clearPieceBitmapCache();
    }

    private void clearPieceBitmapCache() {
        for (int type = 0; type < 7; type++) {
            if (whitePieceBitmaps[type] != null) { whitePieceBitmaps[type].recycle(); whitePieceBitmaps[type] = null; }
            if (blackPieceBitmaps[type] != null) { blackPieceBitmaps[type].recycle(); blackPieceBitmaps[type] = null; }
        }
        pieceBitmapSize = -1;
    }

    /** নির্দিষ্ট গুটি-টাইপ ও রঙের জন্য গ্লসি (৩D-আভাযুক্ত) আইকন বিটম্যাপ তৈরি/ক্যাশ করে ফেরত দেয়। */
    private Bitmap getPieceBitmap(int pieceType, boolean isWhite, int size) {
        if (pieceBitmapSize != size) {
            clearPieceBitmapCache();
            pieceBitmapSize = size;
        }
        Bitmap[] cache = isWhite ? whitePieceBitmaps : blackPieceBitmaps;
        if (cache[pieceType] != null) return cache[pieceType];

        Drawable icon = pieceDrawables[pieceType];
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas bmpCanvas = new Canvas(bmp);

        // নিচে একটা বড়সড় বিপরীত-রঙা (contrasting) আউটলাইন সিলুয়েট আঁকা হয় — শুধু এভাবেই সাদা
        // গুটি হালকা ঘরে বা কালো গুটি গাঢ় ঘরে ভালোভাবে চোখে পড়ে; আসল আইকনটা তার কিছুটা ছোট
        // আকারে উপরে বসিয়ে দিলে চারপাশে একটা পাতলা "রিম" থেকে যায়।
        int outlineMargin = Math.max(2, Math.round(size * 0.10f));
        int outlineColor = isWhite ? 0xFF3A2405 : 0xFFFFF6DA;
        icon.setBounds(0, 0, size, size);
        icon.setColorFilter(outlineColor, PorterDuff.Mode.SRC_IN);
        icon.draw(bmpCanvas);

        int inner = size - outlineMargin * 2;
        icon.setBounds(outlineMargin, outlineMargin, outlineMargin + inner, outlineMargin + inner);
        // "সাদা" পক্ষের গুটি এখন সোনালি রঙে আঁকা হয় (ক্রিম-সাদার বদলে) — হালকা ঘরের সাথে আর মিশে যায় না
        icon.setColorFilter(isWhite ? 0xFFF6C948 : 0xFF0A0A08, PorterDuff.Mode.SRC_IN);
        icon.draw(bmpCanvas);

        // গ্লসি গ্র্যাডিয়েন্ট ওভারলে — শুধু আইকনের সিলুয়েটের ভেতরেই বসে (SRC_ATOP), উপরে হালকা নিচে গাঢ়
        int colorTop = isWhite ? 0xFFFFE58A : 0xFF5A5A54;
        int colorBottom = isWhite ? 0xFFC68F1F : 0xFF0A0A08;
        Paint gradPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gradPaint.setShader(new LinearGradient(0, 0, 0, size, colorTop, colorBottom, Shader.TileMode.CLAMP));
        gradPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        bmpCanvas.drawRect(0, 0, size, size, gradPaint);

        icon.setColorFilter(null);
        icon.setBounds(0, 0, size, size);
        cache[pieceType] = bmp;
        return bmp;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (board == null) return;

        float boardPx = cellSize * 8f;

        // --- কাঠের ফ্রেম: হালকা ছায়া + বর্ডার, বোর্ডটাকে টেবিলের উপর বসানো একটা রিয়েল সেটের মতো দেখায় ---
        RectF frameRect = new RectF(boardMargin * 0.18f, boardMargin * 0.18f + boardMargin * 0.12f,
                boardMargin + boardPx + boardMargin * 0.82f, boardMargin + boardPx + boardMargin * 0.82f + boardMargin * 0.12f);
        canvas.drawRoundRect(frameRect, boardMargin * 0.35f, boardMargin * 0.35f, frameShadowPaint);

        RectF frameOuter = new RectF(boardMargin * 0.22f, boardMargin * 0.22f,
                boardMargin + boardPx + boardMargin * 0.78f, boardMargin + boardPx + boardMargin * 0.78f);
        canvas.drawRoundRect(frameOuter, boardMargin * 0.35f, boardMargin * 0.35f, framePaint);
        canvas.drawRoundRect(frameOuter, boardMargin * 0.35f, boardMargin * 0.35f, frameEdgePaint);

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                boolean light = (r + c) % 2 == 0;
                float left = boardMargin + c * cellSize, top = boardMargin + r * cellSize;
                canvas.drawRect(left, top, left + cellSize, top + cellSize, light ? lightPaint : darkPaint);
            }
        }

        // --- ফাইল (a-h) ও র‍্যাঙ্ক (1-8) কোঅর্ডিনেট লেবেল ---
        float labelBaselineAdj = labelPaint.getTextSize() * 0.35f;
        for (int c = 0; c < 8; c++) {
            char file = (char) ('a' + c);
            float cx = boardMargin + c * cellSize + cellSize / 2f;
            canvas.drawText(String.valueOf(file), cx, boardMargin + boardPx + boardMargin * 0.62f, labelPaint);
        }
        Paint.Align prevAlign = labelPaint.getTextAlign();
        labelPaint.setTextAlign(Paint.Align.CENTER);
        for (int r = 0; r < 8; r++) {
            int rank = 8 - r;
            float cy = boardMargin + r * cellSize + cellSize / 2f + labelBaselineAdj;
            canvas.drawText(String.valueOf(rank), boardMargin * 0.5f, cy, labelPaint);
        }
        labelPaint.setTextAlign(prevAlign);

        if (board.lastFrom != -1) {
            drawSquareOverlay(canvas, board.lastFrom, lastMovePaint);
            drawSquareOverlay(canvas, board.lastTo, lastMovePaint);
        }

        int sideInCheck = 0;
        if (board.isKingInCheck(1)) sideInCheck = 1;
        else if (board.isKingInCheck(-1)) sideInCheck = -1;
        if (sideInCheck != 0) {
            int ks = board.findKing(sideInCheck);
            if (ks != -1) drawSquareOverlay(canvas, ks, checkPaint);
        }

        if (selectedSquare != -1) {
            drawSquareOverlay(canvas, selectedSquare, highlightPaint);
        }

        for (int i = 0; i < 64; i++) {
            int p = board.sq[i];
            if (p == 0) continue;
            int r = ChessBoard.row(i), c = ChessBoard.col(i);
            float left = boardMargin + c * cellSize, top = boardMargin + r * cellSize;
            float cx = left + cellSize / 2f;

            // মাটিতে পড়া হালকা ছায়া — গুটিগুলোকে বোর্ডের উপর "বসে থাকা" মনে করাতে সাহায্য করে
            float shadowCy = top + cellSize * 0.84f;
            canvas.save();
            canvas.scale(1f, 0.28f, cx, shadowCy);
            canvas.drawCircle(cx, shadowCy, cellSize * 0.24f, pieceShadowPaint);
            canvas.restore();

            boolean isWhite = p > 0;
            int pieceType = ChessBoard.pieceType(p);

            float pad = cellSize * 0.07f;
            int size = Math.max(1, (int) (cellSize - pad * 2));
            Bitmap iconBmp = getPieceBitmap(pieceType, isWhite, size);

            float destLeft = left + (cellSize - size) / 2f;
            float destTop = top + (cellSize - size) / 2f - (cellSize * 0.08f);
            canvas.drawBitmap(iconBmp, destLeft, destTop, null);
        }

        for (ChessMove m : selectedMoves) {
            int r = ChessBoard.row(m.to), c = ChessBoard.col(m.to);
            float cx = boardMargin + c * cellSize + cellSize / 2f, cy = boardMargin + r * cellSize + cellSize / 2f;
            boolean capture = board.sq[m.to] != 0 || m.enPassant;
            if (capture) {
                RectF rect = new RectF(boardMargin + c * cellSize + 4, boardMargin + r * cellSize + 4,
                        boardMargin + (c + 1) * cellSize - 4, boardMargin + (r + 1) * cellSize - 4);
                canvas.drawRoundRect(rect, 10, 10, captureRingPaint);
            } else {
                canvas.drawCircle(cx, cy, cellSize * 0.14f, dotPaint);
            }
        }

        if (hintFrom != -1 && hintTo != -1) {
            drawSquareOverlay(canvas, hintFrom, hintPaint, true);
            drawSquareOverlay(canvas, hintTo, hintPaint, true);
        }
    }

    private void drawSquareOverlay(Canvas canvas, int square, Paint paint) {
        drawSquareOverlay(canvas, square, paint, false);
    }

    private void drawSquareOverlay(Canvas canvas, int square, Paint paint, boolean stroke) {
        int r = ChessBoard.row(square), c = ChessBoard.col(square);
        float left = boardMargin + c * cellSize, top = boardMargin + r * cellSize;
        if (stroke) {
            canvas.drawRect(left + 3, top + 3, left + cellSize - 3, top + cellSize - 3, paint);
        } else {
            canvas.drawRect(left, top, left + cellSize, top + cellSize, paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_DOWN) return true;
        if (board == null || inputLocked) return true;

        int humanColor = humanIsWhite ? 1 : -1;
        if (vsComputer && board.currentColor() != humanColor) return true;

        int c = (int) ((event.getX() - boardMargin) / cellSize);
        int r = (int) ((event.getY() - boardMargin) / cellSize);
        if (!ChessBoard.onBoard(r, c)) return true;
        int tapped = ChessBoard.square(r, c);
        hintFrom = hintTo = -1;

        if (selectedSquare != -1) {
            ChessMove chosen = null;
            List<ChessMove> matches = new ArrayList<ChessMove>();
            for (ChessMove m : selectedMoves) if (m.to == tapped) matches.add(m);

            if (!matches.isEmpty()) {
                if (matches.size() > 1) {
                    // একাধিক promotion অপশন — Activity-কে জিজ্ঞেস করতে বলা হলো।
                    // ডায়ালগ বন্ধ না হওয়া পর্যন্ত ইনপুট লক করে রাখা হয়, যাতে দ্রুত পরপর ট্যাপ
                    // করলে বোর্ডের অবস্থা এলোমেলো না হয়ে যায়।
                    final int fromSq = selectedSquare, toSq = tapped;
                    selectedSquare = -1;
                    selectedMoves.clear();
                    inputLocked = true;
                    invalidate();
                    if (listener != null) {
                        listener.onNeedPromotionChoice(fromSq, toSq, new PromotionChooser() {
                            @Override
                            public void choose(int pieceType) {
                                inputLocked = false;
                                ChessMove promoMove = new ChessMove(fromSq, toSq, pieceType);
                                applyHumanMove(promoMove);
                            }
                        });
                    }
                    return true;
                } else {
                    chosen = matches.get(0);
                }
            }

            if (chosen != null) {
                selectedSquare = -1;
                selectedMoves.clear();
                applyHumanMove(chosen);
                return true;
            }

            // নিজের অন্য গুটিতে ট্যাপ করলে সিলেকশন বদলাও, নাহলে বাতিল করো
            int p = board.sq[tapped];
            if (p != 0 && ChessBoard.pieceColor(p) == board.currentColor()) {
                selectedSquare = tapped;
                selectedMoves = board.legalMovesFrom(tapped);
            } else {
                selectedSquare = -1;
                selectedMoves.clear();
                if (listener != null) listener.onIllegalTapMessage();
            }
            invalidate();
            return true;
        }

        int p = board.sq[tapped];
        if (p != 0 && ChessBoard.pieceColor(p) == board.currentColor()) {
            selectedSquare = tapped;
            selectedMoves = board.legalMovesFrom(tapped);
        }
        invalidate();
        return true;
    }

    private void applyHumanMove(ChessMove move) {
        board.makeMove(move);
        invalidate();
        if (listener != null) listener.onHumanMoveMade();
        checkEndOrContinue();
    }

    /** চাল দেওয়ার পর গেম-ওভার চেক করে, না হলে দরকার হলে AI-কে ডাকে। */
    private void checkEndOrContinue() {
        if (board.generateLegalMoves(board.currentColor()).isEmpty()) {
            boolean inCheck = board.isKingInCheck(board.currentColor());
            inputLocked = true;
            if (listener != null) {
                if (inCheck) {
                    boolean whiteWins = board.currentColor() == -1; // যে ঘুরে আটকে গেছে সে হেরেছে
                    listener.onGameOver(whiteWins, false);
                } else {
                    listener.onGameOver(false, true);
                }
            }
            return;
        }

        if (vsComputer && board.currentColor() != (humanIsWhite ? 1 : -1)) {
            triggerAiMove();
        }
    }

    private void triggerAiMove() {
        inputLocked = true;
        final ChessBoard sourceBoard = board;
        final ChessBoard searchBoard = sourceBoard.copyForSearch();
        final int aiColor = searchBoard.currentColor();
        ai.findBestMoveAsync(searchBoard, aiColor, new ChessAI.AICallback() {
            @Override
            public void onMoveChosen(ChessMove move) {
                if (sourceBoard != board) return; // Restart হলে stale search result বাতিল
                inputLocked = false;
                if (move == null) { checkEndOrContinue(); return; }
                board.makeMove(move);
                invalidate();
                if (listener != null) listener.onBoardChanged();
                checkEndOrContinue();
            }
        });
    }

    /** হিন্ট বাটনের জন্য — বর্তমান side-to-move-এর সেরা চাল সংক্ষেপে হাইলাইট করে দেখায়। */
    public void showHintForCurrentSide() {
        if (board == null || inputLocked) return;
        final ChessBoard sourceBoard = board;
        final ChessBoard searchBoard = sourceBoard.copyForSearch();
        final int color = searchBoard.currentColor();
        inputLocked = true;
        // strict=true: হিন্ট সবসময় প্রকৃত সেরা চাল দেখাবে, EASY/MEDIUM লেভেলের
        // "loose"/র‍্যান্ডম চাল-বাছাই এখানে প্রযোজ্য নয় (সেটা শুধু AI নিজে চাল দেওয়ার সময়)
        ai.findBestMoveAsync(searchBoard, color, true, new ChessAI.AICallback() {
            @Override
            public void onMoveChosen(ChessMove move) {
                if (sourceBoard != board) return; // Restart হলে stale search result বাতিল
                inputLocked = false;
                if (move != null) {
                    hintFrom = move.from;
                    hintTo = move.to;
                    invalidate();
                }
            }
        });
    }

    public void undoLastMove() {
        if (board == null || inputLocked) return; // AI ব্যাকগ্রাউন্ডে ভাবছে এমন সময় undo করলে
                                                     // দুই থ্রেড একই বোর্ড অবজেক্ট বদলাতে গিয়ে crash হতে পারে
        // মানুষ বনাম AI মোডে একবারে দুই হাফ-মুভ (AI-র চাল + মানুষের চাল) undo করা হয়
        if (board.canUndo()) board.unmakeMove();
        if (vsComputer && board.canUndo() && board.currentColor() != (humanIsWhite ? 1 : -1)) {
            board.unmakeMove();
        }
        selectedSquare = -1;
        selectedMoves.clear();
        hintFrom = hintTo = -1;
        inputLocked = false;
        invalidate();
    }
}
