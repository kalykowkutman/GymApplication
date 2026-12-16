package kg.alatoo.gym.domain;

/** Membership categories. priority: lower number = a request is served earlier. */
public enum MembershipType {
    PREMIUM(1), CORPORATE(2), STANDARD(3), STUDENT(3), BASIC(4);

    private final int priority;

    MembershipType(int priority) { this.priority = priority; }

    public int getPriority() { return priority; }
}
