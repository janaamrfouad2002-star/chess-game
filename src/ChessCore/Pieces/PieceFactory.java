
package ChessCore.Pieces;
import ChessCore.*;

public class PieceFactory {
    public static Piece createPiece(String pieceType, Player owner) {
        switch (pieceType) {
            case "Bishop":
                return new Bishop(owner);
            case "King":
                return new King(owner);
            case "Knight":
                return new Knight(owner);
            case "Pawn":
                return new Pawn(owner);
            case "Queen":
                return new Queen(owner);
            case "Rook":
                return new Rook(owner);
            default:
                throw new IllegalArgumentException("Invalid piece type: " + pieceType);
        }
    }
}


