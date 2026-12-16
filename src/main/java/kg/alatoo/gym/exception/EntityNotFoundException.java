package kg.alatoo.gym.exception;

/** Thrown when nothing is found by key (e.g. unknown member id). */
public class EntityNotFoundException extends GymException {
    public EntityNotFoundException(String message) { super(message); }
}
