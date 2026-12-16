package kg.alatoo.gym.exception;

/** Thrown when an object with the same key already exists. */
public class DuplicateEntityException extends GymException {
    public DuplicateEntityException(String message) { super(message); }
}
