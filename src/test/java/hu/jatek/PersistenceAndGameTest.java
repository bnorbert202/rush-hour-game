package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PersistenceAndGameTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Pálya mentése fájlba és visszatöltése hibamentesen")
    void testSaveAndLoadBoard() throws IOException {
        BoardFileManager fileManager = new BoardFileManager();
        List<Vehicle> original = List.of(
                new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL),
                new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL)
        );

        Path saveFile = tempDir.resolve("test_board.txt");
        fileManager.saveToFile(original, saveFile.toString());

        List<Vehicle> loaded = fileManager.loadFromFile(saveFile.toString());
        assertEquals(original, loaded);
    }

    @Test
    @DisplayName("Nem létező fájl esetén IOException keletkezik")
    void testLoadNonExistentFileThrowsException() {
        BoardFileManager fileManager = new BoardFileManager();
        assertThrows(IOException.class, () -> fileManager.loadFromFile("nem_letezo_fajl_123.txt"));
    }

    @Test
    @DisplayName("H2 High Score adatbázis rögzíti és rangsorolja a győzelmeket")
    void testHighScoreDatabase() {
        String memUrl = "jdbc:h2:mem:test_scores_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1";
        HighScoreRepository repo = new HighScoreRepository(memUrl);

        repo.recordWin("Player");
        repo.recordWin("Player");
        repo.recordWin("Anna");

        Map<String, Integer> top = repo.getTopScores(5);
        assertEquals(2, top.get("Player"));
        assertEquals(1, top.get("Anna"));
    }

    @Test
    @DisplayName("Game osztály futása Mockito segítségével (győzelem és adatbázis mentés ellenőrzése)")
    void testGameWinFlowWithMockito() throws IOException {
        BoardFileManager mockFileManager = mock(BoardFileManager.class);
        HighScoreRepository mockRepo = mock(HighScoreRepository.class);

        when(mockFileManager.loadFromFile(anyString())).thenReturn(List.of(
                new Vehicle("A", 2, 9, 2, Orientation.HORIZONTAL),
                new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL)
        ));

        // Bemenet: név = Player, nehézség = 1, AI = n, pálya betöltése = load teszt.txt, nyerő lépés = A 3 11
        String simulatedInput = "Player\n1\nn\nload teszt.txt\nA 3 11\n";
        Scanner scanner = new Scanner(simulatedInput);

        Game game = new Game(new MovementValidator(), mockFileManager, mockRepo, scanner);
        game.start();

        verify(mockRepo, times(1)).recordWin("Player");
        verify(mockRepo, atLeastOnce()).getTopScores(anyInt());
    }

    @Test
    @DisplayName("Bármikori 'exit' parancsra azonnal kilép a játék")
    void testImmediateExitAtAnyPrompt() {
        BoardFileManager mockFileManager = mock(BoardFileManager.class);
        HighScoreRepository mockRepo = mock(HighScoreRepository.class);

        // Kilépés rögtön a nehézségi szint bekérésénél
        Scanner scanner = new Scanner("Player\nexit\n");
        Game game = new Game(new MovementValidator(), mockFileManager, mockRepo, scanner);

        assertDoesNotThrow(game::start);
        verify(mockRepo, never()).recordWin(anyString());
    }
}