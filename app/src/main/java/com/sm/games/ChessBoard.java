package com.sm.games;

import java.util.ArrayList;
import java.util.List;

/**
 * সম্পূর্ণ দাবার নিয়ম মেনে বোর্ড-স্টেট ও লিগ্যাল-মুভ জেনারেশন।
 * বোর্ড ৬৪ ঘরের int অ্যারে — মান পজিটিভ মানে সাদা, নেগেটিভ মানে কালো, ০ মানে খালি।
 * abs(value): 1=Pawn, 2=Knight, 3=Bishop, 4=Rook, 5=Queen, 6=King
 * square index = row*8+col ; row 0 = কালোর দিক (উপরে) , row 7 = সাদার দিক (নিচে)
 */
public class ChessBoard {

    public static final int EMPTY = 0;
    public static final int PAWN = 1, KNIGHT = 2, BISHOP = 3, ROOK = 4, QUEEN = 5, KING = 6;

    public int[] sq = new int[64];
    public boolean whiteToMove = true;

    public boolean wKingMoved = false, bKingMoved = false;
    public boolean wRookAMoved = false, wRookHMoved = false;
    public boolean bRookAMoved = false, bRookHMoved = false;
    public int enPassantSquare = -1;

    // শেষ চাল হাইলাইট করার জন্য
    public int lastFrom = -1, lastTo = -1;

    private static final int WKING_SQ = 60, WROOK_A_SQ = 56, WROOK_H_SQ = 63;
    private static final int BKING_SQ = 4, BROOK_A_SQ = 0, BROOK_H_SQ = 7;

    private static class UndoState {
        int[] sq;
        boolean whiteToMove, wKingMoved, bKingMoved, wRookAMoved, wRookHMoved, bRookAMoved, bRookHMoved;
        int enPassantSquare, lastFrom, lastTo;
    }

    private final List<UndoState> history = new ArrayList<UndoState>();

    /**
     * Creates an isolated position snapshot for background search. The search copy owns
     * its own undo history; the UI board is never mutated by AI search.
     */
    public ChessBoard copyForSearch() {
        ChessBoard copy = new ChessBoard();
        System.arraycopy(this.sq, 0, copy.sq, 0, this.sq.length);
        copy.whiteToMove = this.whiteToMove;
        copy.wKingMoved = this.wKingMoved;
        copy.bKingMoved = this.bKingMoved;
        copy.wRookAMoved = this.wRookAMoved;
        copy.wRookHMoved = this.wRookHMoved;
        copy.bRookAMoved = this.bRookAMoved;
        copy.bRookHMoved = this.bRookHMoved;
        copy.enPassantSquare = this.enPassantSquare;
        copy.lastFrom = this.lastFrom;
        copy.lastTo = this.lastTo;
        return copy;
    }

    public void setupInitial() {
        for (int i = 0; i < 64; i++) sq[i] = EMPTY;
        int[] backRankB = {-ROOK, -KNIGHT, -BISHOP, -QUEEN, -KING, -BISHOP, -KNIGHT, -ROOK};
        int[] backRankW = {ROOK, KNIGHT, BISHOP, QUEEN, KING, BISHOP, KNIGHT, ROOK};
        for (int c = 0; c < 8; c++) {
            sq[0 * 8 + c] = backRankB[c];
            sq[1 * 8 + c] = -PAWN;
            sq[6 * 8 + c] = PAWN;
            sq[7 * 8 + c] = backRankW[c];
        }
        whiteToMove = true;
        wKingMoved = bKingMoved = false;
        wRookAMoved = wRookHMoved = bRookAMoved = bRookHMoved = false;
        enPassantSquare = -1;
        lastFrom = lastTo = -1;
        history.clear();
    }

    public static int row(int square) { return square / 8; }
    public static int col(int square) { return square % 8; }
    public static int square(int r, int c) { return r * 8 + c; }
    public static boolean onBoard(int r, int c) { return r >= 0 && r < 8 && c >= 0 && c < 8; }

    /**
     * নির্দিষ্ট রঙের (1=সাদা, -1=কালো) কতগুলো গুটি বোর্ড থেকে হারিয়ে গেছে (অর্থাৎ প্রতিপক্ষ ক্যাপচার
     * করেছে) তা হিসেব করে। ইনডেক্স PAWN..QUEEN (KING বাদে) অনুযায়ী গণনা রিটার্ন করে।
     */
    public int[] capturedCounts(int color) {
        int[] present = new int[7];
        for (int i = 0; i < 64; i++) {
            int p = sq[i];
            if (p == 0) continue;
            if ((p > 0 ? 1 : -1) != color) continue;
            present[Math.abs(p)]++;
        }
        int[] captured = new int[7];
        captured[PAWN]   = Math.max(0, 8 - present[PAWN]);
        captured[KNIGHT] = Math.max(0, 2 - present[KNIGHT]);
        captured[BISHOP] = Math.max(0, 2 - present[BISHOP]);
        captured[ROOK]   = Math.max(0, 2 - present[ROOK]);
        captured[QUEEN]  = Math.max(0, 1 - present[QUEEN]);
        return captured;
    }

    public static int pieceColor(int p) { return p == 0 ? 0 : (p > 0 ? 1 : -1); }
    public static int pieceType(int p) { return Math.abs(p); }

    public boolean isWhite(int color) { return color == 1; }

    // ---------- ATTACK DETECTION ----------

    public boolean isSquareAttacked(int targetSquare, int byColor) {
        int tr = row(targetSquare), tc = col(targetSquare);

        // pawn attacks
        int pawnRowDir = byColor == 1 ? 1 : -1; // সাদা পন আক্রমণ করে উপর থেকে (row+1) কারণ সাদা নিজে row কমায়
        int prow = tr + pawnRowDir;
        if (onBoard(prow, tc - 1) && sq[square(prow, tc - 1)] == byColor * PAWN) return true;
        if (onBoard(prow, tc + 1) && sq[square(prow, tc + 1)] == byColor * PAWN) return true;

        // knight attacks
        int[][] kOff = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        for (int[] o : kOff) {
            int r = tr + o[0], c = tc + o[1];
            if (onBoard(r, c) && sq[square(r, c)] == byColor * KNIGHT) return true;
        }

        // king adjacency
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = tr + dr, c = tc + dc;
                if (onBoard(r, c) && sq[square(r, c)] == byColor * KING) return true;
            }
        }

        // sliding: bishop/queen (diagonals)
        int[][] diagDirs = {{-1,-1},{-1,1},{1,-1},{1,1}};
        for (int[] d : diagDirs) {
            int r = tr + d[0], c = tc + d[1];
            while (onBoard(r, c)) {
                int p = sq[square(r, c)];
                if (p != EMPTY) {
                    if (pieceColor(p) == byColor && (pieceType(p) == BISHOP || pieceType(p) == QUEEN)) return true;
                    break;
                }
                r += d[0]; c += d[1];
            }
        }

        // sliding: rook/queen (straight)
        int[][] straightDirs = {{-1,0},{1,0},{0,-1},{0,1}};
        for (int[] d : straightDirs) {
            int r = tr + d[0], c = tc + d[1];
            while (onBoard(r, c)) {
                int p = sq[square(r, c)];
                if (p != EMPTY) {
                    if (pieceColor(p) == byColor && (pieceType(p) == ROOK || pieceType(p) == QUEEN)) return true;
                    break;
                }
                r += d[0]; c += d[1];
            }
        }

        return false;
    }

    public int findKing(int color) {
        int target = color * KING;
        for (int i = 0; i < 64; i++) if (sq[i] == target) return i;
        return -1;
    }

    public boolean isKingInCheck(int color) {
        int ks = findKing(color);
        if (ks == -1) return false;
        return isSquareAttacked(ks, -color);
    }

    // ---------- MOVE GENERATION (PSEUDO-LEGAL) ----------

    public List<ChessMove> generatePseudoMoves(int color) {
        List<ChessMove> moves = new ArrayList<ChessMove>();
        for (int i = 0; i < 64; i++) {
            int p = sq[i];
            if (p == EMPTY || pieceColor(p) != color) continue;
            int type = pieceType(p);
            switch (type) {
                case PAWN: genPawnMoves(i, color, moves); break;
                case KNIGHT: genKnightMoves(i, color, moves); break;
                case BISHOP: genSlidingMoves(i, color, moves, new int[][]{{-1,-1},{-1,1},{1,-1},{1,1}}); break;
                case ROOK: genSlidingMoves(i, color, moves, new int[][]{{-1,0},{1,0},{0,-1},{0,1}}); break;
                case QUEEN: genSlidingMoves(i, color, moves, new int[][]{{-1,-1},{-1,1},{1,-1},{1,1},{-1,0},{1,0},{0,-1},{0,1}}); break;
                case KING: genKingMoves(i, color, moves); break;
                default: break;
            }
        }
        return moves;
    }

    private void genPawnMoves(int from, int color, List<ChessMove> moves) {
        int r = row(from), c = col(from);
        int dir = -color; // সাদা(1): row কমে ; কালো(-1): row বাড়ে
        int startRow = color == 1 ? 6 : 1;
        int promoteRow = color == 1 ? 0 : 7;

        int r1 = r + dir;
        if (onBoard(r1, c) && sq[square(r1, c)] == EMPTY) {
            addPawnMoveOrPromotion(from, square(r1, c), promoteRow, r1, moves);
            int r2 = r + dir * 2;
            if (r == startRow && onBoard(r2, c) && sq[square(r2, c)] == EMPTY) {
                moves.add(new ChessMove(from, square(r2, c)));
            }
        }
        for (int dc : new int[]{-1, 1}) {
            int cc = c + dc;
            if (!onBoard(r1, cc)) continue;
            int destSq = square(r1, cc);
            int target = sq[destSq];
            if (target != EMPTY && pieceColor(target) == -color) {
                addPawnMoveOrPromotion(from, destSq, promoteRow, r1, moves);
            } else if (destSq == enPassantSquare && target == EMPTY) {
                moves.add(new ChessMove(from, destSq, 0, false, false, true));
            }
        }
    }

    private void addPawnMoveOrPromotion(int from, int to, int promoteRow, int destRow, List<ChessMove> moves) {
        if (destRow == promoteRow) {
            moves.add(new ChessMove(from, to, QUEEN));
            moves.add(new ChessMove(from, to, ROOK));
            moves.add(new ChessMove(from, to, BISHOP));
            moves.add(new ChessMove(from, to, KNIGHT));
        } else {
            moves.add(new ChessMove(from, to));
        }
    }

    private void genKnightMoves(int from, int color, List<ChessMove> moves) {
        int r = row(from), c = col(from);
        int[][] offs = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        for (int[] o : offs) {
            int nr = r + o[0], nc = c + o[1];
            if (!onBoard(nr, nc)) continue;
            int target = sq[square(nr, nc)];
            if (target == EMPTY || pieceColor(target) == -color) moves.add(new ChessMove(from, square(nr, nc)));
        }
    }

    private void genSlidingMoves(int from, int color, List<ChessMove> moves, int[][] dirs) {
        int r = row(from), c = col(from);
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            while (onBoard(nr, nc)) {
                int target = sq[square(nr, nc)];
                if (target == EMPTY) {
                    moves.add(new ChessMove(from, square(nr, nc)));
                } else {
                    if (pieceColor(target) == -color) moves.add(new ChessMove(from, square(nr, nc)));
                    break;
                }
                nr += d[0]; nc += d[1];
            }
        }
    }

    private void genKingMoves(int from, int color, List<ChessMove> moves) {
        int r = row(from), c = col(from);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (!onBoard(nr, nc)) continue;
                int target = sq[square(nr, nc)];
                if (target == EMPTY || pieceColor(target) == -color) moves.add(new ChessMove(from, square(nr, nc)));
            }
        }

        // castling
        boolean kingMoved = color == 1 ? wKingMoved : bKingMoved;
        int kingHome = color == 1 ? WKING_SQ : BKING_SQ;
        if (!kingMoved && from == kingHome && !isKingInCheck(color)) {
            boolean rookAMoved = color == 1 ? wRookAMoved : bRookAMoved;
            boolean rookHMoved = color == 1 ? wRookHMoved : bRookHMoved;
            int rookA = color == 1 ? WROOK_A_SQ : BROOK_A_SQ;
            int rookH = color == 1 ? WROOK_H_SQ : BROOK_H_SQ;
            int homeRow = row(kingHome);

            if (!rookHMoved && sq[rookH] == color * ROOK) {
                int f = square(homeRow, 5), g = square(homeRow, 6);
                if (sq[f] == EMPTY && sq[g] == EMPTY
                        && !isSquareAttacked(f, -color) && !isSquareAttacked(g, -color)) {
                    moves.add(new ChessMove(from, g, 0, true, false, false));
                }
            }
            if (!rookAMoved && sq[rookA] == color * ROOK) {
                int d = square(homeRow, 3), cSq = square(homeRow, 2), b = square(homeRow, 1);
                if (sq[d] == EMPTY && sq[cSq] == EMPTY && sq[b] == EMPTY
                        && !isSquareAttacked(d, -color) && !isSquareAttacked(cSq, -color)) {
                    moves.add(new ChessMove(from, cSq, 0, false, true, false));
                }
            }
        }
    }

    // ---------- LEGAL MOVES (check-filtered) ----------

    public List<ChessMove> generateLegalMoves(int color) {
        List<ChessMove> pseudo = generatePseudoMoves(color);
        List<ChessMove> legal = new ArrayList<ChessMove>();
        for (ChessMove m : pseudo) {
            makeMove(m);
            if (!isKingInCheck(color)) legal.add(m);
            unmakeMove();
        }
        return legal;
    }

    public List<ChessMove> legalMovesFrom(int fromSquare) {
        int color = pieceColor(sq[fromSquare]);
        if (color == 0) return new ArrayList<ChessMove>();
        List<ChessMove> all = generateLegalMoves(color);
        List<ChessMove> result = new ArrayList<ChessMove>();
        for (ChessMove m : all) if (m.from == fromSquare) result.add(m);
        return result;
    }

    // ---------- MAKE / UNMAKE ----------

    public void makeMove(ChessMove m) {
        UndoState u = new UndoState();
        u.sq = sq.clone();
        u.whiteToMove = whiteToMove;
        u.wKingMoved = wKingMoved; u.bKingMoved = bKingMoved;
        u.wRookAMoved = wRookAMoved; u.wRookHMoved = wRookHMoved;
        u.bRookAMoved = bRookAMoved; u.bRookHMoved = bRookHMoved;
        u.enPassantSquare = enPassantSquare;
        u.lastFrom = lastFrom; u.lastTo = lastTo;
        history.add(u);

        int moving = sq[m.from];
        int color = pieceColor(moving);

        if (m.enPassant) {
            int capturedPawnSq = square(row(m.from), col(m.to));
            sq[capturedPawnSq] = EMPTY;
        }

        int placed = moving;
        if (m.promotion != 0) placed = color * m.promotion;

        sq[m.to] = placed;
        sq[m.from] = EMPTY;

        if (m.castleKingside || m.castleQueenside) {
            int homeRow = row(m.from);
            if (m.castleKingside) {
                int rookFrom = square(homeRow, 7), rookTo = square(homeRow, 5);
                sq[rookTo] = sq[rookFrom];
                sq[rookFrom] = EMPTY;
            } else {
                int rookFrom = square(homeRow, 0), rookTo = square(homeRow, 3);
                sq[rookTo] = sq[rookFrom];
                sq[rookFrom] = EMPTY;
            }
        }

        if (pieceType(moving) == KING) {
            if (color == 1) wKingMoved = true; else bKingMoved = true;
        }
        if (m.from == WROOK_A_SQ || m.to == WROOK_A_SQ) wRookAMoved = true;
        if (m.from == WROOK_H_SQ || m.to == WROOK_H_SQ) wRookHMoved = true;
        if (m.from == BROOK_A_SQ || m.to == BROOK_A_SQ) bRookAMoved = true;
        if (m.from == BROOK_H_SQ || m.to == BROOK_H_SQ) bRookHMoved = true;

        if (pieceType(moving) == PAWN && Math.abs(row(m.to) - row(m.from)) == 2) {
            enPassantSquare = (m.from + m.to) / 2;
        } else {
            enPassantSquare = -1;
        }

        lastFrom = m.from;
        lastTo = m.to;
        whiteToMove = !whiteToMove;
    }

    public void unmakeMove() {
        if (history.isEmpty()) return;
        UndoState u = history.remove(history.size() - 1);
        sq = u.sq;
        whiteToMove = u.whiteToMove;
        wKingMoved = u.wKingMoved; bKingMoved = u.bKingMoved;
        wRookAMoved = u.wRookAMoved; wRookHMoved = u.wRookHMoved;
        bRookAMoved = u.bRookAMoved; bRookHMoved = u.bRookHMoved;
        enPassantSquare = u.enPassantSquare;
        lastFrom = u.lastFrom; lastTo = u.lastTo;
    }

    public boolean canUndo() { return !history.isEmpty(); }

    public int currentColor() { return whiteToMove ? 1 : -1; }

    /** true হলে বর্তমান side-to-move-এর কোনো বৈধ চাল নেই (checkmate অথবা stalemate)। */
    public boolean isGameOver() {
        return generateLegalMoves(currentColor()).isEmpty();
    }
}
