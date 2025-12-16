/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GUI;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Stack;
import javax.swing.*;

import ChessCore.ClassicChessGame;
import ChessCore.*;
import ChessCore.Pieces.*;
import static ChessCore.Player.WHITE;

public class ChessBoard extends JPanel {

    private final JPanel[][] tiles = new JPanel[8][8];
    private final JLabel[][] pieceLabels = new JLabel[8][8];
    String firstClick = null;
    String secondClick = null;
    ChessCore.ClassicChessGame game = new ClassicChessGame();
    ChessCore.ChessBoard backendChessBoard = game.getBoard();
    Square s1;
    Square s2;
    private Player currentPlayer = WHITE;
    boolean flip;

    public ChessBoard() {
        Dimension dims = new Dimension(64, 64);
        setLayout(new GridLayout(8, 8));
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                JPanel b = new JPanel();
                b.setPreferredSize(dims);
                b.setMinimumSize(dims);
                if ((i + j + 1) % 2 == 0) {
                    b.setBackground(Color.WHITE);
                } else {
                    b.setBackground(Color.BLACK);
                }
                add(b);
                tiles[i][j] = b;
                tiles[i][j].addMouseListener(new TileClickListener(i, j));
                JLabel pieceLabel = new JLabel();
                pieceLabel.setHorizontalAlignment(JLabel.CENTER);
                pieceLabel.setVerticalAlignment(JLabel.TOP);
                b.add(pieceLabel);
                pieceLabels[i][j] = pieceLabel;

            }
        }
        initializep();

    }




    private void addChessPiece(String pieceType, int row, int col) {
        ImageIcon icon = new ImageIcon(pieceType + ".png");
        pieceLabels[row][col].setIcon(icon);

    }
    private String GetPieceImagePath(Piece piece) {

        String color;
        String type = null;

        if (piece.getOwner() == WHITE) {
            color = "White";
        } else {
            color = "Black";
        }

        if (piece instanceof King) {
            type = "King";
        } else if (piece instanceof Queen) {
            type = "Queen";
        } else if (piece instanceof Bishop) {
            type = "Bishop";
        } else if (piece instanceof Rook) {
            type = "Rook";
        } else if (piece instanceof Knight) {
            type = "Knight";
        } else if (piece instanceof Pawn) {
            type = "Pawn";
        }

        return color + type + ".png";
    }
    public void initializep() {
        for (int row = 0; row < 8; row++)
            for (int col = 0; col < 8; col++) {
                Square s = new Square(BoardFile.values()[col], BoardRank.values()[row]);
                Piece piece = game.getPieceAtSquare(s);

                if (piece != null) {

                    PieceFactory pieceFactory = new PieceFactory();
                    piece = pieceFactory.createPiece(piece.getClass().getSimpleName(), piece.getOwner());


                    String imagePath = GetPieceImagePath(piece);


                    ImageIcon icon = new ImageIcon(imagePath);
                    pieceLabels[7 - row][col].setIcon(icon);
                }
            }

    }


    private String GetPieceName(Piece piece) {
        String color;
        String type = null;
        if (piece.getOwner() == WHITE) {
            color = "White";
        } else {
            color = "Black";
        }
        if (piece instanceof King) {
            type = "King";
        }
        if (piece instanceof Queen) {
            type = "Queen";
        }
        if (piece instanceof Bishop) {
            type = "Bishop";
        }
        if (piece instanceof Rook) {
            type = "Rook";
        }
        if (piece instanceof Knight) {
            type = "Knight";
        }
        if (piece instanceof Pawn) {
            type = "Pawn";
        }
        return color + "" + type;

    }

    private class TileClickListener extends MouseAdapter {

        private final int row;
        private final int col;

        public TileClickListener(int row, int col) {
            this.row = row;
            this.col = col;

        }

        @Override
        public void mouseClicked(MouseEvent e) {

            System.out.println("Clicked on tile at row: " + row + ", col: " + col);
            Piece clickedPiece = null;
            if (game.getWhoseTurn() == Player.BLACK) {
                clickedPiece = backendChessBoard.getPieceAtSquare(new Square(BoardFile.values()[col], BoardRank.values()[row]));
            } else {
                clickedPiece = backendChessBoard.getPieceAtSquare(new Square(BoardFile.values()[col], BoardRank.values()[row]));
            }

            Move mo = null;
            if (firstClick == null) {
                //First click
                //firstClick = row + "" + col;
                if (game.getWhoseTurn() == Player.BLACK) {
                    s1 = new Square(BoardFile.values()[col], BoardRank.values()[row]);
                } else {
                    s1 = new Square(BoardFile.values()[col], BoardRank.values()[7 - row]);
                }
                ArrayList<Square> validMoves = new ArrayList<>(game.getAllValidMovesFromSquare(s1));
                for (Square square : validMoves) {
                    if (game.getWhoseTurn() == Player.BLACK) {
                        tiles[square.getRank().ordinal()][square.getFile().ordinal()].setBackground(Color.GREEN);

                    } else {
                        tiles[7 - square.getRank().ordinal()][square.getFile().ordinal()].setBackground(Color.GREEN);

                    }
                }
                firstClick = row + "" + col;
            } else {
                String secondClick = row + "" + col;
                if (game.getWhoseTurn() == Player.BLACK) {
                    s2 = new Square(BoardFile.values()[col], BoardRank.values()[row]);
                } else {
                    s2 = new Square(BoardFile.values()[col], BoardRank.values()[7 - row]);
                }
                System.out.println(s1.getFile() + "  " + s1.getRank());
                String move = firstClick + "," + secondClick;
                System.out.println("Move: " + move);
                mo = new Move(s1, s2);
                System.out.println(s2.getFile() + "  " + s2.getRank());
                if (game.makeMove(mo)) {
                    updateBoard();
                    repaint();
                } else {
                    JOptionPane.showMessageDialog(getRootPane(), "Invalid move");
                }
                firstClick = null;
                resetTileColors();
            }
            if (mo != null) {
                if (game.makeMove(mo)) {
                    //movesHistory.push(mo);
                    promotePawn(row, col);  // Check for pawn promotion after a move
                    updateBoard();
                    repaint();
                    currentPlayer = (currentPlayer == WHITE) ? Player.BLACK : Player.WHITE;
                } else {
                    //JOptionPane.showMessageDialog(getRootPane(), "Invalid move");
                }
                if (game.getGameStatus() == GameStatus.WHITE_UNDER_CHECK) {
                    Square kingpos = Utilities.getKingSquare(game.getWhoseTurn(), game.getBoard());
                    int rank = kingpos.getRank().getValue();
                    int file = kingpos.getFile().getValue();
                    tiles[rank][file].setBackground(Color.RED);
                } else if (game.getGameStatus() == GameStatus.BLACK_UNDER_CHECK) {
                    Square kingpos = Utilities.getKingSquare(game.getWhoseTurn(), game.getBoard());
                    int rank = kingpos.getRank().getValue();
                    int file = kingpos.getFile().getValue();
                    tiles[rank][file].setBackground(Color.RED);
                }
                if (game.getGameStatus() == GameStatus.WHITE_WON) {
                    JOptionPane.showMessageDialog(getRootPane(), "WHITE WON");
                } else if (game.getGameStatus() == GameStatus.BLACK_WON) {
                    JOptionPane.showMessageDialog(getRootPane(), "BLACK WON");
                }
                if (game.getGameStatus() == GameStatus.INSUFFICIENT_MATERIAL) {
                    JOptionPane.showMessageDialog(getRootPane(), "Insufficent material");
                }
                if (game.getGameStatus() == GameStatus.STALEMATE) {
                    JOptionPane.showMessageDialog(getRootPane(), "Stalemate");
                }
            }
        }
    }

    private void resetTileColors() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Color initialColor = ((i + j + 1) % 2 == 0) ? Color.WHITE : Color.BLACK;
                tiles[i][j].setBackground(initialColor);
            }
        }
    }

    private void flipBoard(Boolean flip) {
        removeAll();
        revalidate();
        repaint();
        if (!flip) {
            for (int i = 0; i < 8; i++) {
                for (int j = 7; j >= 0; j--) {
                    add(tiles[i][j]);
                }
            }
        } else {
            for (int i = 7; i >= 0; i--) {
                for (int j = 0; j < 8; j++) {
                    add(tiles[i][j]);
                }
            }
        }

        validate();
        repaint();
    }

    public void undoLastMove() {
        ChessCore.ChessBoard lastState = game.undo();
        if (lastState != null) {
            backendChessBoard = lastState;
            updateBoard();
            currentPlayer = Utilities.revertPlayer(currentPlayer);
            repaint();
        }
    }

    public void updateBoard() {
        if (game.getWhoseTurn() == WHITE) {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    //ChessCore.Square square = new Square(BoardFile.values()[j], BoardRank.values()[i]);
                    Piece piece = backendChessBoard.getPieceAtSquare(new Square(BoardFile.values()[j], BoardRank.values()[7 - i]));
                    if (piece != null) {
                        String pieceIdentifier = GetPieceName(piece);
                        ImageIcon icon = new ImageIcon(pieceIdentifier + ".png");
                        pieceLabels[i][j].setIcon(icon);
                    } else {
                        pieceLabels[i][j].setIcon(null);
                    }
                }
            }
            revalidate();
            repaint();
        } else {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    //ChessCore.Square square = new Square(BoardFile.values()[j], BoardRank.values()[i]);
                    Piece piece = backendChessBoard.getPieceAtSquare(new Square(BoardFile.values()[j], BoardRank.values()[i]));
                    if (piece != null) {
                        String pieceIdentifier = GetPieceName(piece);
                        ImageIcon icon = new ImageIcon(pieceIdentifier + ".png");
                        pieceLabels[i][j].setIcon(icon);
                    } else {
                        pieceLabels[i][j].setIcon(null);
                    }

                }
            }
            revalidate();
            repaint();
        }

    }

    private void promotePawn(int row, int col) {
        // Check if the pawn is eligible for promotion (reached the last rank)
        if ((currentPlayer == Player.WHITE && row == 0) || (currentPlayer == Player.BLACK && row == 7)) {
            Object[] options = {"Queen", "Rook", "Bishop", "Knight"};

            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Choose a piece to promote your pawn:",
                    "Pawn Promotion",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            Piece promotedPiece = null;
            Move move = null;

            switch (choice) {
                case 0:
                    promotedPiece = new Queen(currentPlayer);
                    move = new Move(s1, s2, PawnPromotion.Queen);
                    break;
                case 1:
                    promotedPiece = new Rook(currentPlayer);
                    move = new Move(s1, s2, PawnPromotion.Rook);
                    break;
                case 2:
                    promotedPiece = new Bishop(currentPlayer);
                    move = new Move(s1, s2, PawnPromotion.Bishop);
                    break;
                case 3:
                    promotedPiece = new Knight(currentPlayer);
                    move = new Move(s1, s2, PawnPromotion.Knight);
                    break;
                default:
                    // Default to Queen if no valid choice is made
                    promotedPiece = new Queen(currentPlayer);
                    move = new Move(s1, s2, PawnPromotion.Queen);
                    break;
            }

            if (game.makeMove(move)) {

                backendChessBoard.setPieceAtSquare(new Square(BoardFile.values()[col], BoardRank.values()[row]), promotedPiece);
                updateBoard();
            } else {
                JOptionPane.showMessageDialog(getRootPane(), "Invalid move");
            }
//            backendChessBoard.setPieceAtSquare(new Square(BoardFile.values()[col], BoardRank.values()[row]), promotedPiece);

            updateBoard();
        }
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Chess");
        JPanel p = new JPanel();
        ChessBoard chessBoard = new ChessBoard();
        chessBoard.initializep();
        f.add(chessBoard);

        JButton undoButton = new JButton("Undo");
        p.add(undoButton);
        undoButton.addActionListener(e -> chessBoard.undoLastMove());
        f.add(p, BorderLayout.SOUTH);

        f.pack();
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);

        //chessBoard.promotePawn();
    }
}
