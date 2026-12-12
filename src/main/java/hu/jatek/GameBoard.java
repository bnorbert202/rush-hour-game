package hu.jatek;

import java.util.ArrayList;
import java.util.List;

public class GameBoard {
    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;

    public GameBoard(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new ArrayList<>();
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public List<Vehicle> getVehicles() { return vehicles; }

    // Megkeresi a járművet a betűjele alapján (nem számít, hogy kis- vagy nagybetűt írtunk be)
    public Vehicle findVehicleById(String id) {
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    // Akkor nyertünk, ha az "X" autó jobb széle eléri a pálya jobb oldalát (pl. 4-es oszlop + 2 hossz = 6)
    public boolean isGameWon() {
        Vehicle redCar = findVehicleById("X");
        if (redCar == null) {
            return false;
        }
        return (redCar.getCol() + redCar.getLength()) == cols;
    }

    // Összeállít egy 6x6-os mátrixot a jelenlegi állásról: ahol van jármű, ott az ID-ja szerepel, amúgy null
    public String[][] buildOccupiedMap() {
        String[][] map = new String[rows][cols];
        for (Vehicle v : vehicles) {
            for (int i = 0; i < v.getLength(); i++) {
                if (v.getOrientation() == Orientation.HORIZONTAL) {
                    map[v.getRow()][v.getCol() + i] = v.getId();
                } else {
                    map[v.getRow() + i][v.getCol()] = v.getId();
                }
            }
        }
        return map;
    }

    // Kirajzolja a táblát a konzolra koordinátákkal együtt
    public void printBoard() {
        String[][] map = buildOccupiedMap();
        System.out.println("\n    0  1  2  3  4  5");
        System.out.println("  +------------------+");
        for (int r = 0; r < rows; r++) {
            System.out.print(r + " | ");
            for (int c = 0; c < cols; c++) {
                String val = map[r][c];
                System.out.print((val == null ? "." : val) + "  ");
            }
            // A kijárat fixen a 2-es sor jobb oldalán van
            if (r == 2) {
                System.out.println("==> EXIT");
            } else {
                System.out.println("|");
            }
        }
        System.out.println("  +------------------+");
    }
}