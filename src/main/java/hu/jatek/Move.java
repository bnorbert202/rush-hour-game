package hu.jatek;

import java.util.Objects;

/**
 * Egy tervezett vagy végrehajtott lépést reprezentáló modellosztály.
 */
public class Move {

    private final Vehicle vehicle;
    private final int targetRow;
    private final int targetCol;

    /**
     * Létrehoz egy új lépés objektumot.
     *
     * @param vehicle   a mozgatni kívánt jármű
     * @param targetRow a cél sorindex
     * @param targetCol a cél oszlopindex
     */
    public Move(Vehicle vehicle, int targetRow, int targetCol) {
        this.vehicle = vehicle;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getTargetRow() {
        return targetRow;
    }

    public int getTargetCol() {
        return targetCol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Move move = (Move) o;
        return targetRow == move.targetRow
                && targetCol == move.targetCol
                && Objects.equals(vehicle, move.vehicle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicle, targetRow, targetCol);
    }

    @Override
    public String toString() {
        return "Move{"
                + "vehicleId='" + (vehicle != null ? vehicle.getId() : "null") + '\''
                + ", targetRow=" + targetRow
                + ", targetCol=" + targetCol
                + '}';
    }
}