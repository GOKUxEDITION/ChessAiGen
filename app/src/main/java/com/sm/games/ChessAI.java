package com.sm.games;

import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.Random;

/**
 * মিনিম্যাক্স + আলফা-বেটা প্রুনিং AI — "Beginner/Casual" শক্তির।
 * ভারী কাজ ব্যাকগ্রাউন্ড থ্রেডে চলে যাতে UI আটকে না যায়।
 *
 * পারফরম্যান্স নোট: ChessBoard.makeMove() প্রতিটা চালের জন্য পুরো ৬৪-ঘরের বোর্ড ক্লোন করে
 * (undo history-র জন্য)। গভীর সার্চে (depth ৪-৬) এই ক্লোনিং লাখ লাখ বার হতে পারতো, যার
 * কারণেই "Black is thinking..." অবস্থায় গেম আটকে যাচ্ছিলো। সমাধান: সময়-সীমাবদ্ধ (time-boxed)
 * iterative deepening — যতটুকু সময় বাজেটে কুলায় ততটুকুই গভীরে খোঁজে, তারপর যা পাওয়া গেছে
 * তাই দিয়ে দেয়। এতে সার্চ আর কখনোই একটা নির্দিষ্ট সময়ের বেশি নেয় না, তাই গেম আটকাবে না।
 */
public class ChessAI {

    public interface AICallback {
        void onMoveChosen(ChessMove move);
    }

    private static final int[] PIECE_VALUE = {0, 100, 320, 330, 500, 900, 0};

    // যেকোনো ডিফিকাল্টিতেই AI-কে এর বেশি সময় ভাবতে দেওয়া হয় না — এতেই "আটকে যাওয়া" বন্ধ হয়।
    private static final long TIME_BUDGET_MS = 1200;
    // এত নোড পরীক্ষা করার পর একবার সময় চেক করা হয় (System.nanoTime() ঘন ঘন ডাকলে নিজেই ধীর হয়ে যায়)
    private static final int NODE_CHECK_INTERVAL = 1024;

    private final Random random = new Random();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final int maxDepth;
    // দুর্বল/সহজ লেভেলে সেরা চালের কাছাকাছি (centipawn মার্জিনের মধ্যে) যেকোনো চাল থেকে
    // এলোমেলোভাবে বাছাই করা হয় — এতে AI টা "loose"/মানুষের মতো ভুলপ্রবণ মনে হয়, প্রতিবার
    // নিখুঁত সেরা চাল খেলে না।
    private final int looseMarginCp;

    private long deadline;
    private int nodeCount;
    private static class TimeUpException extends RuntimeException {}
    private final TimeUpException TIME_UP = new TimeUpException();

    public ChessAI(int searchDepth) {
        this.maxDepth = Math.max(1, searchDepth);
        // depth যত কম (সহজ), মার্জিন তত বড় -> তত বেশি "loose"/ক্ষমাশীল চাল বাছাই
        if (maxDepth <= 1) looseMarginCp = 90;
        else if (maxDepth == 2) looseMarginCp = 45;
        else looseMarginCp = 0; // হার্ড লেভেলে সবসময় সেরা চাল
    }

    /** ব্যাকগ্রাউন্ড থ্রেডে সেরা চাল খোঁজে, তারপর মেইন থ্রেডে callback দেয়।
     *  AI নিজে চাল দেওয়ার সময় ব্যবহার হয় — তাই সহজ/মাঝারি লেভেলে "loose"/ভুলপ্রবণ চাল আসতে পারে। */
    public void findBestMoveAsync(final ChessBoard board, final int color, final AICallback callback) {
        findBestMoveAsync(board, color, false, callback);
    }

    /**
     * strict = true হলে difficulty-এর looseMarginCp উপেক্ষা করে সবসময় প্রকৃত সেরা চাল ফেরত দেয় —
     * Hint বাটনের জন্য এটা ব্যবহার করা উচিত, নাহলে সহজ লেভেলে হিন্টও "ভুলভাল"/র‍্যান্ডম চাল দেখাবে।
     */
    public void findBestMoveAsync(final ChessBoard board, final int color, final boolean strict, final AICallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final ChessMove best = findBestMove(board, color, strict);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMoveChosen(best);
                    }
                });
            }
        }).start();
    }

    public ChessMove findBestMove(final ChessBoard board, int color) {
        return findBestMove(board, color, false);
    }

    public ChessMove findBestMove(final ChessBoard board, int color, boolean strict) {
        List<ChessMove> legalMoves = board.generateLegalMoves(color);
        if (legalMoves.isEmpty()) return null;
        if (legalMoves.size() == 1) return legalMoves.get(0);

        deadline = System.currentTimeMillis() + TIME_BUDGET_MS;
        nodeCount = 0;

        // সাধারণ মুভ-অর্ডারিং: ক্যাপচার চালগুলো আগে পরীক্ষা করলে আলফা-বেটা প্রুনিং দ্রুত কাজ করে
        java.util.Collections.sort(legalMoves, new java.util.Comparator<ChessMove>() {
            @Override
            public int compare(ChessMove a, ChessMove b) {
                return score(b) - score(a);
            }
            int score(ChessMove m) {
                return board.sq[m.to] != 0 ? 10 : 0;
            }
        });

        // এই ভ্যারিয়েবলগুলোতে প্রতিটা সম্পূর্ণ-হওয়া depth-এর ফলাফল জমা থাকে
        ChessMove bestMoveOverall = legalMoves.get(0);
        int[] lastScores = new int[legalMoves.size()];

        int depthReached = 0;
        try {
            for (int depth = 1; depth <= maxDepth; depth++) {
                int[] scoresThisDepth = new int[legalMoves.size()];
                ChessMove bestThisDepth = legalMoves.get(0);
                int bestScore = color == 1 ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;

                for (int i = 0; i < legalMoves.size(); i++) {
                    ChessMove m = legalMoves.get(i);
                    board.makeMove(m);
                    int val;
                    try {
                        val = minimax(board, depth - 1, alpha, beta, color == 1 ? -1 : 1);
                    } finally {
                        // TimeUpException-এ ও এই makeMove অবশ্যই unmake করতে হবে, নাহলে আসল গেম
                        // বোর্ডটাই (যেটাতে সরাসরি সার্চ চলছে) নষ্ট হয়ে যাবে
                        board.unmakeMove();
                    }
                    scoresThisDepth[i] = val;

                    if (color == 1 && val > bestScore) { bestScore = val; bestThisDepth = m; alpha = Math.max(alpha, val); }
                    if (color == -1 && val < bestScore) { bestScore = val; bestThisDepth = m; beta = Math.min(beta, val); }
                }

                // এই depth সম্পূর্ণ শেষ হয়েছে (মাঝপথে TIME_UP হয়নি) -> ফলাফল নির্ভরযোগ্য, রাখো
                bestMoveOverall = bestThisDepth;
                lastScores = scoresThisDepth;
                depthReached = depth;

                // পরের depth-এ যাওয়ার আগে সামান্য সময় বাকি আছে কিনা দেখো, নাহলে থামো
                if (System.currentTimeMillis() >= deadline) break;

                // চাল-ক্রম আপডেট করো: এই depth-এ যেগুলো ভালো স্কোর করেছে সেগুলো আগে রাখো,
                // পরের (গভীরতর) iteration-এ আলফা-বেটা প্রুনিং আরও কার্যকর হয়
                reorderByScore(legalMoves, scoresThisDepth, color);
            }
        } catch (TimeUpException e) {
            // সময় শেষ -- সর্বশেষ *সম্পূর্ণ* depth-এর ফলাফল ব্যবহার করা হবে (bestMoveOverall)
        }

        if (strict || looseMarginCp <= 0 || depthReached == 0) return bestMoveOverall;

        // "Loose" মোড: সেরা স্কোরের কাছাকাছি (মার্জিনের মধ্যে) যেকোনো চাল থেকে এলোমেলোভাবে বাছাই
        return pickLooseMove(legalMoves, lastScores, color, bestMoveOverall);
    }

    private void reorderByScore(List<ChessMove> moves, final int[] scores, final int color) {
        Integer[] idx = new Integer[moves.size()];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, new java.util.Comparator<Integer>() {
            @Override public int compare(Integer a, Integer b) {
                return color == 1 ? scores[b] - scores[a] : scores[a] - scores[b];
            }
        });
        List<ChessMove> reordered = new java.util.ArrayList<ChessMove>(moves.size());
        int[] reorderedScores = new int[scores.length];
        for (int i = 0; i < idx.length; i++) {
            reordered.add(moves.get(idx[i]));
            reorderedScores[i] = scores[idx[i]];
        }
        moves.clear();
        moves.addAll(reordered);
        System.arraycopy(reorderedScores, 0, scores, 0, scores.length);
    }

    private ChessMove pickLooseMove(List<ChessMove> moves, int[] scores, int color, ChessMove fallback) {
        int bestScore = color == 1 ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int s : scores) {
            if (color == 1 && s > bestScore) bestScore = s;
            if (color == -1 && s < bestScore) bestScore = s;
        }
        java.util.List<ChessMove> candidates = new java.util.ArrayList<ChessMove>();
        for (int i = 0; i < moves.size(); i++) {
            int diff = color == 1 ? (bestScore - scores[i]) : (scores[i] - bestScore);
            if (diff <= looseMarginCp) candidates.add(moves.get(i));
        }
        if (candidates.isEmpty()) return fallback;
        return candidates.get(random.nextInt(candidates.size()));
    }

    private int minimax(ChessBoard board, int depth, int alpha, int beta, int colorToMove) {
        if (++nodeCount % NODE_CHECK_INTERVAL == 0 && System.currentTimeMillis() >= deadline) {
            throw TIME_UP;
        }

        List<ChessMove> moves = board.generateLegalMoves(colorToMove);
        if (moves.isEmpty()) {
            if (board.isKingInCheck(colorToMove)) {
                // checkmate — যত দ্রুত মেট হয় তত বেশি মান, ধারার গভীরতা দিয়ে সমন্বয়
                return colorToMove == 1 ? (-100000 - depth) : (100000 + depth);
            }
            return 0; // stalemate draw
        }
        if (depth == 0) return evaluate(board);

        if (colorToMove == 1) {
            int best = Integer.MIN_VALUE;
            for (ChessMove m : moves) {
                board.makeMove(m);
                int val;
                try {
                    val = minimax(board, depth - 1, alpha, beta, -1);
                } finally {
                    board.unmakeMove();
                }
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break;
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (ChessMove m : moves) {
                board.makeMove(m);
                int val;
                try {
                    val = minimax(board, depth - 1, alpha, beta, 1);
                } finally {
                    board.unmakeMove();
                }
                best = Math.min(best, val);
                beta = Math.min(beta, best);
                if (beta <= alpha) break;
            }
            return best;
        }
    }

    private int evaluate(ChessBoard board) {
        int score = 0;
        for (int i = 0; i < 64; i++) {
            int p = board.sq[i];
            if (p == 0) continue;
            int type = ChessBoard.pieceType(p);
            int val = PIECE_VALUE[type];

            // কেন্দ্রের ঘরগুলোর জন্য সামান্য বোনাস, বেশি "জীবন্ত" চাল বাছাই করতে সাহায্য করে
            int r = ChessBoard.row(i), c = ChessBoard.col(i);
            double centerDist = Math.abs(3.5 - r) + Math.abs(3.5 - c);
            int posBonus = (int) (6 - centerDist);

            score += (p > 0 ? 1 : -1) * (val + Math.max(0, posBonus));
        }

        int mobilityWhite = board.generatePseudoMoves(1).size();
        int mobilityBlack = board.generatePseudoMoves(-1).size();
        score += (mobilityWhite - mobilityBlack) * 2;

        return score;
    }
}
