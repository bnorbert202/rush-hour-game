package hu.jatek;

// Egyetlen mozgatási kísérlet adatait fogja össze (mit és hova akarunk eltolni)
public class Move {
    private final Vehicle vehicle;
    private final int targetRow;
    private final int targetCol;

    public Move(Vehicle vehicle, int targetRow, int targetCol) {
        this.vehicle = vehicle;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
    }

    public Vehicle getVehicle() { return vehicle; }
    public int getTargetRow() { return targetRow; }
    public int getTargetCol() { return targetCol; }
}