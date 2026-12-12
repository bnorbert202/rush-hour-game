package hu.jatek;

public class Vehicle {
    private final String id;               // Azonosító karakter a táblán (az "X" mindig a piros főautó)
    private final int length;              // Hány mezőt foglal el (2 = személyautó, 3 = kamion)
    private final Orientation orientation; // Vízszintes vagy függőleges elhelyezkedés
    private int row;                       // A jármű bal felső sarkának aktuális sora (0-tól)
    private int col;                       // A jármű bal felső sarkának aktuális oszlopa (0-tól)

    public Vehicle(String id, int length, Orientation orientation, int row, int col) {
        this.id = id;
        this.length = length;
        this.orientation = orientation;
        this.row = row;
        this.col = col;
    }

    public String getId() { return id; }
    public int getLength() { return length; }
    public Orientation getOrientation() { return orientation; }
    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }
}