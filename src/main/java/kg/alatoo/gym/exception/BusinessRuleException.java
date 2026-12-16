package kg.alatoo.gym.exception;

/** Thrown when an operation breaks a business rule (class is full, wrong member type, ...). */
public class BusinessRuleException extends GymException {
    public BusinessRuleException(String message) { super(message); }
}
