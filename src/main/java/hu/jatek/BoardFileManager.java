package hu.jatek;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * A játéktábla szövegfájlból történő betöltéséért és fájlba mentéséért felelős osztály.
 */
public class BoardFileManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileManager.class);

    /**
     * Elmenti a játéktábla aktuális járműveit egy megadott szövegfájlba.
     *
     * @param vehicles a táblán található járművek listája
     * @param filePath a célfájl elérési útja
     * @throws IOException ha a fájl írása sikertelen
     */
    public void saveToFile(List<Vehicle> vehicles, String filePath) throws IOException {
        LOGGER.info("Játéktábla mentése fájlba: {}", filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# Rush Hour pályaállás (ID,SOR,OSZLOP,HOSSZ,IRÁNY)");
            writer.newLine();
            for (Vehicle v : vehicles) {
                String line = String.format("%s,%d,%d,%d,%s",
                        v.getId(),
                        v.getRow(),
                        v.getCol(),
                        v.getLength(),
                        v.getOrientation().name());
                writer.write(line);
                writer.newLine();
            }
            LOGGER.info("Sikeres mentés ({} jármű).", vehicles.size());
        } catch (IOException e) {
            LOGGER.error("Hiba a fájl mentése közben: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Betölti a járművek listáját egy szövegfájlból.
     * Ha a fájl nem létezik vagy hibás formátumú, kivételt dob vagy üres listával jelzi.
     *
     * @param filePath a forrásfájl elérési útja
     * @return a beolvasott járművek listája
     * @throws IOException ha a fájl nem olvasható vagy érvénytelen adatot tartalmaz
     */
    public List<Vehicle> loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            LOGGER.warn("A megadott pályafájl nem található: {}", filePath);
            throw new IOException("A fájl nem létezik: " + filePath);
        }

        LOGGER.info("Pálya betöltése fájlból: {}", filePath);
        List<Vehicle> vehicles = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split(",");
                if (parts.length != 5) {
                    LOGGER.warn("Érvénytelen sor a fájlban ({}. sor): {}", lineNumber, trimmed);
                    throw new IOException("Hibás formátum a(z) " + lineNumber + ". sorban.");
                }

                String id = parts[0].trim();
                int row = Integer.parseInt(parts[1].trim());
                int col = Integer.parseInt(parts[2].trim());
                int length = Integer.parseInt(parts[3].trim());
                Orientation orientation = Orientation.valueOf(parts[4].trim().toUpperCase());

                vehicles.add(new Vehicle(id, row, col, length, orientation));
            }
        } catch (IllegalArgumentException e) {
            LOGGER.error("Hibás szám vagy irány formátum a fájlban: {}", e.getMessage());
            throw new IOException("Érvénytelen adat a pályafájlban: " + e.getMessage(), e);
        }

        if (vehicles.isEmpty()) {
            LOGGER.warn("A pályafájl nem tartalmazott érvényes járművet.");
            throw new IOException("A pályafájl üres.");
        }

        LOGGER.info("Sikeres betöltés: {} jármű beolvasva.", vehicles.size());
        return vehicles;
    }
}