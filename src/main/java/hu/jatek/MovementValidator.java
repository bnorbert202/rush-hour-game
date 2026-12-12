package hu.jatek;

public class MovementValidator {

    // Végigellenőrzi a lépés szabályosságát; ha bármi gond van, kivételt dob a pontos okkal
    public static void validateMove(Move move, GameBoard board) throws MovementValidatorException {
        Vehicle vehicle = move.getVehicle();
        Orientation orientation = vehicle.getOrientation();

        // Vízszintes jármű csak oszlopot válthat, függőleges csak sort
        if (orientation == Orientation.HORIZONTAL && move.getTargetRow() != vehicle.getRow()) {
            throw new MovementValidatorException("Horizontal vehicle cannot move vertically!");
        }
        if (orientation == Orientation.VERTICAL && move.getTargetCol() != vehicle.getCol()) {
            throw new MovementValidatorException("Vertical vehicle cannot move horizontally!");
        }

        // Kiszámoljuk a teljes szakaszt a régi és az új pozíció között, hogy az átugrást is kiszűrjük
        int minPos, maxPos;
        if (orientation == Orientation.HORIZONTAL) {
            int currentStart = vehicle.getCol();
            int targetStart = move.getTargetCol();
            minPos = Math.min(currentStart, targetStart);
            maxPos = Math.max(currentStart, targetStart) + vehicle.getLength() - 1;
        } else {
            int currentStart = vehicle.getRow();
            int targetStart = move.getTargetRow();
            minPos = Math.min(currentStart, targetStart);
            maxPos = Math.max(currentStart, targetStart) + vehicle.getLength() - 1;
        }

        // Ne lógjon ki a jármű eleje vagy vége a 6x6-os tábláról
        int maxLimit = (orientation == Orientation.HORIZONTAL) ? board.getCols() : board.getRows();
        if (minPos < 0 || maxPos >= maxLimit) {
            throw new MovementValidatorException("Move goes out of board boundaries!");
        }

        // Végignézzük az érintett mezőket: ha van ott valami, ami nem saját maga, akkor ütközés történt
        String[][] map = board.buildOccupiedMap();
        for (int p = minPos; p <= maxPos; p++) {
            int r = (orientation == Orientation.HORIZONTAL) ? vehicle.getRow() : p;
            int c = (orientation == Orientation.HORIZONTAL) ? p : vehicle.getCol();

            if (map[r][c] != null && !map[r][c].equals(vehicle.getId())) {
                throw new MovementValidatorException("Collision detected with vehicle: " + map[r][c]);
            }
        }
    }
}