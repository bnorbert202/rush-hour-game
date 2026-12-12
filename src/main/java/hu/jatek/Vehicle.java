package hu.jatek;

import java.util.Objects;

/**
 * Egy jármű adatait és állapotát reprezentáló modellosztály (Value Object).
 */
public class Vehicle {

    private final String id;
    private int row;
    private int col;
    private final int length;
    private final Orientation orientation;

    /**
     * Létrehoz egy új járművet a megadott paraméterekkel.
     *
     * @param id          a jármű egyedi azonosítója (pl. "A", "B", "C")
     * @param row         kezdő sorindex (0-tól)
     * @param col         kezdő oszlopindex (0-tól)
     * @param length      a jármű hossza mezőkben (2 vagy 3)
     * @param orientation a jármű tájolása (HORIZONTAL vagy VERTICAL)
     */
    public Vehicle(String id, int row, int col, int length, Orientation orientation) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = orientation;
    }

    public String getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return row == vehicle.row
                && col == vehicle.col
                && length == vehicle.length
                && Objects.equals(id, vehicle.id)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id='" + id + '\''
                + ", row=" + row
                + ", col=" + col
                + ", length=" + length
                + ", orientation=" + orientation
                + '}';
    }
}