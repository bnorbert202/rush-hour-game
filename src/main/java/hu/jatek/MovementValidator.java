package hu.jatek;

/**
 * A játékszabályok és a járműmozgások érvényességének ellenőrzéséért felelős osztály.
 */
public class MovementValidator {

    /**
     * Ellenőrzi, hogy a megadott lépés szabályos-e az aktuális játéktáblán.
     *
     * @param board az aktuális játéktábla
     * @param move  a tervezett lépés
     * @throws MovementValidatorException ha a lépés bármelyik játékszabályt sérti
     */
    public void validate(GameBoard board, Move move) throws MovementValidatorException {
        if (board == null || move == null || move.getVehicle() == null) {
            throw new MovementValidatorException("Érvénytelen lépés vagy üres tábla/jármű.");
        }

        Vehicle vehicle = move.getVehicle();
        int startRow = vehicle.getRow();
        int startCol = vehicle.getCol();
        int targetRow = move.getTargetRow();
        int targetCol = move.getTargetCol();
        int length = vehicle.getLength();

        if (startRow == targetRow && startCol == targetCol) {
            throw new MovementValidatorException("A jármű már ezen a pozíción áll.");
        }

        // Iránytartás és átlós mozgás tiltása
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (targetRow != startRow) {
                throw new MovementValidatorException(
                        "A vízszintes (HORIZONTAL) jármű csak soron belül mozoghat!");
            }
            if (targetCol < 0 || targetCol + length > board.getCols()) {
                throw new MovementValidatorException("A lépés kilóg a játéktábláról!");
            }
        } else {
            if (targetCol != startCol) {
                throw new MovementValidatorException(
                        "A függőleges (VERTICAL) jármű csak oszlopon belül mozoghat!");
            }
            if (targetRow < 0 || targetRow + length > board.getRows()) {
                throw new MovementValidatorException("A lépés kilóg a játéktábláról!");
            }
        }

        // Útvonalon lévő összes köztes és célmező ellenőrzése (átugrás és ütközés tiltása)
        char[][] grid = board.getOccupancyGrid();
        char ownSymbol = vehicle.getId().charAt(0);

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            int minCol = Math.min(startCol, targetCol);
            int maxCol = Math.max(startCol, targetCol) + length - 1;
            for (int c = minCol; c <= maxCol; c++) {
                if (grid[startRow][c] != '.' && grid[startRow][c] != ownSymbol) {
                    throw new MovementValidatorException(
                            "Ütközés! Útban van egy másik jármű (" + grid[startRow][c] + ").");
                }
            }
        } else {
            int minRow = Math.min(startRow, targetRow);
            int maxRow = Math.max(startRow, targetRow) + length - 1;
            for (int r = minRow; r <= maxRow; r++) {
                if (grid[r][startCol] != '.' && grid[r][startCol] != ownSymbol) {
                    throw new MovementValidatorException(
                            "Ütközés! Útban van egy másik jármű (" + grid[r][startCol] + ").");
                }
            }
        }
    }
}