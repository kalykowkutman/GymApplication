package kg.alatoo.gym.domain;

import java.time.LocalDateTime;

/** A request a member sends to the staff. Served by priority of the member's type, then by age. */
public class ServiceRequest {
    public enum Type { PERSONAL_SESSION, LOCKER, FREEZE, COMPLAINT }
    public enum Status { NEW, DONE, REJECTED }

    private final long id;
    private final String memberId;
    private final String memberName;
    private final MembershipType memberType;
    private final Type type;
    private Status status;
    private final LocalDateTime createdAt;

    public ServiceRequest(long id, String memberId, String memberName, MembershipType memberType,
                          Type type, Status status, LocalDateTime createdAt) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberType = memberType;
        this.type = type;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public MembershipType getMemberType() { return memberType; }
    public Type getType() { return type; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getPriority() { return memberType.getPriority(); }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof ServiceRequest r && id == r.id); }

    @Override
    public int hashCode() { return Long.hashCode(id); }

    @Override
    public String toString() { return "#" + id + " " + type + " from " + memberName + " (" + memberType + ")"; }
}
