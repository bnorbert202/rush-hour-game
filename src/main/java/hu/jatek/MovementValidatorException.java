package hu.jatek;

// Saját kivételosztály, amit akkor dobunk, ha egy lépés sérti a játékszabályokat
public class MovementValidatorException extends Exception {
    public MovementValidatorException(String message) {
        super(message);
    }
}