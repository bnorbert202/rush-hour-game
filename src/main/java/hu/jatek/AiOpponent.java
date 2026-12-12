package hu.jatek;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A gépi ellenfél (AI) lépéseit kiszámító osztály.
 * Saját célautóját ("B") próbálja a bal oldali kijárathoz (0. oszlop) juttatni,
 * vagy akadályozó járműveket mozgat.
 */
public class AiOpponent {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiOpponent.class);
    private static final Random RANDOM = new Random();

    /**
     * Végrehajt egy érvényes lépést az AI nevében.
     *
     * @param board             az aktuális játéktábla
     * @param validator         a lépésellenőrző
     * @param lastPlayerMovedId a játékos által utoljára mozgatott jármű azonosítója
     * @return a végrehajtott Move objektum, vagy null ha nem tudott lépni
     */
    public static Move makeMove(GameBoard board, MovementValidator validator, String lastPlayerMovedId) {
        List<Move> allValidMoves = new ArrayList<>();
        List<Move> priorityMoves = new ArrayList<>();

        for (Vehicle v : board.getVehicles()) {
            // A játékos "A" autóját az AI nem mozgathatja
            if ("A".equalsIgnoreCase(v.getId()) || "X".equalsIgnoreCase(v.getId())) {
                continue;
            }
            // Ping-pong hatás elkerülése: ne nyúljon rögtön ahhoz, amit a játékos épp eltolt
            if (lastPlayerMovedId != null && lastPlayerMovedId.equalsIgnoreCase(v.getId())) {
                continue;
            }

            if (v.getOrientation() == Orientation.HORIZONTAL) {
                for (int c = 0; c <= board.getCols() - v.getLength(); c++) {
                    if (c == v.getCol()) {
                        continue;
                    }
                    Move candidate = new Move(v, v.getRow(), c);
                    if (isMoveValid(board, validator, candidate)) {
                        allValidMoves.add(candidate);
                        // Ha a saját "B" autóját balra (0 felé) viszi, az kiemelt prioritás!
                        if ("B".equalsIgnoreCase(v.getId()) && c < v.getCol()) {
                            priorityMoves.add(candidate);
                        }
                    }
                }
            } else {
                for (int r = 0; r <= board.getRows() - v.getLength(); r++) {
                    if (r == v.getRow()) {
                        continue;
                    }
                    Move candidate = new Move(v, r, v.getCol());
                    if (isMoveValid(board, validator, candidate)) {
                        allValidMoves.add(candidate);
                        // Ha szabaddá teszi a 3-as sort a B autó előtt, vagy elállja a 2-es sort A előtt
                        if (r <= GameBoard.PLAYER_A_EXIT_ROW && r + v.getLength() > GameBoard.PLAYER_A_EXIT_ROW) {
                            priorityMoves.add(candidate);
                        }
                    }
                }
            }
        }

        List<Move> pool = !priorityMoves.isEmpty() ? priorityMoves : allValidMoves;
        if (pool.isEmpty()) {
            LOGGER.info("Az AI nem talált érvényes lépést ebben a körben.");
            return null;
        }

        Move chosen = pool.get(RANDOM.nextInt(pool.size()));
        chosen.getVehicle().setRow(chosen.getTargetRow());
        chosen.getVehicle().setCol(chosen.getTargetCol());
        LOGGER.info("AI lépett: {} -> ({}, {})",
                chosen.getVehicle().getId(), chosen.getTargetRow(), chosen.getTargetCol());
        return chosen;
    }

    private static boolean isMoveValid(GameBoard board, MovementValidator validator, Move move) {
        try {
            validator.validate(board, move);
            return true;
        } catch (MovementValidatorException e) {
            return false;
        }
    }
}