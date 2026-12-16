package kg.alatoo.gym.exception;

/** Base class of all business exceptions of the gym application. */
public abstract class GymException extends RuntimeException {
    protected GymException(String message) { super(message); }
}
