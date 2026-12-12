package hu.jatek;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AiOpponent {

    private static final Random RANDOM = new Random();

    // Az ellenfél lép egyet, de nem nyúlhat ahhoz az autóhoz, amit a játékos épp most mozdított el
    public static void makeMove(GameBoard board, String lastPlayerMovedId, int turnNumber) {
        // Minden 2. körben az ellenfél "várakozik", így a játékos valóban előre tud haladni
        if (turnNumber % 2 == 0) {
            System.out.println(">> AI OPPONENT: Watching traffic (skips this turn)...");
            return;
        }

        List<Move> blockingMoves = new ArrayList<>();
        List<Move> allValidMoves = new ArrayList<>();

        Vehicle redCar = board.findVehicleById("X");
        int redExitStartCol = (redCar != null) ? redCar.getCol() + redCar.getLength() : 0;

        for (Vehicle v : board.getVehicles()) {
            // Sem a játékos X autóját, sem a játékos által épp most eltolt járművet nem mozgathatja vissza
            if ("X".equalsIgnoreCase(v.getId()) || v.getId().equalsIgnoreCase(lastPlayerMovedId)) {
                continue;
            }

            if (v.getOrientation() == Orientation.HORIZONTAL) {
                for (int col = 0; col <= board.getCols() - v.getLength(); col++) {
                    if (col == v.getCol()) continue;
                    Move candidate = new Move(v, v.getRow(), col);
                    if (isMoveValid(candidate, board)) {
                        allValidMoves.add(candidate);
                    }
                }
            } else {
                for (int row = 0; row <= board.getRows() - v.getLength(); row++) {
                    if (row == v.getRow()) continue;
                    Move candidate = new Move(v, row, v.getCol());
                    if (isMoveValid(candidate, board)) {
                        allValidMoves.add(candidate);

                        // Kiemelt blokkolás, ha a függőleges jármű az X autó előtt áll és fedi a 2-es sort
                        boolean isInFrontOfRedCar = v.getCol() >= redExitStartCol;
                        boolean coversExitRow = (row <= 2) && (row + v.getLength() - 1 >= 2);
                        if (isInFrontOfRedCar && coversExitRow) {
                            blockingMoves.add(candidate);
                        }
                    }
                }
            }
        }

        if (allValidMoves.isEmpty()) {
            System.out.println(">> AI OPPONENT: No valid moves available, skipping turn.");
            return;
        }

        Move chosenMove = !blockingMoves.isEmpty()
                ? blockingMoves.get(RANDOM.nextInt(blockingMoves.size()))
                : allValidMoves.get(RANDOM.nextInt(allValidMoves.size()));

        Vehicle targetVehicle = chosenMove.getVehicle();
        targetVehicle.setRow(chosenMove.getTargetRow());
        targetVehicle.setCol(chosenMove.getTargetCol());

        System.out.println(">> AI OPPONENT moved vehicle '" + targetVehicle.getId()
                + "' to (" + chosenMove.getTargetRow() + ", " + chosenMove.getTargetCol() + ")!");
    }

    private static boolean isMoveValid(Move move, GameBoard board) {
        try {
            MovementValidator.validateMove(move, board);
            return true;
        } catch (MovementValidatorException e) {
            return false;
        }
    }
}