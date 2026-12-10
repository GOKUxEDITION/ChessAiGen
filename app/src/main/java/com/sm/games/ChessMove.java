package com.sm.games;

/**
 * একটা একক চাল (move) — from square থেকে to square, প্রয়োজনে promotion/castle/en-passant ফ্ল্যাগসহ।
 * square index = row*8 + col, row 0 = কালোর ব্যাক-র‍্যাঙ্ক (উপরে), row 7 = সাদার ব্যাক-র‍্যাঙ্ক (নিচে)।
 */
public class ChessMove {
    public final int from;
    public final int to;
    public final int promotion; // 0 = নেই, নাহলে 2=Knight,3=Bishop,4=Rook,5=Queen
    public final boolean castleKingside;
    public final boolean castleQueenside;
    public final boolean enPassant;

    public ChessMove(int from, int to) {
        this(from, to, 0, false, false, false);
    }

    public ChessMove(int from, int to, int promotion) {
        this(from, to, promotion, false, false, false);
    }

    public ChessMove(int from, int to, int promotion, boolean castleKingside, boolean castleQueenside, boolean enPassant) {
        this.from = from;
        this.to = to;
        this.promotion = promotion;
        this.castleKingside = castleKingside;
        this.castleQueenside = castleQueenside;
        this.enPassant = enPassant;
    }

    public boolean sameFromTo(ChessMove other) {
        return other != null && this.from == other.from && this.to == other.to;
    }
}
