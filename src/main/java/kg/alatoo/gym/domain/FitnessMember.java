package kg.alatoo.gym.domain;

import java.util.Objects;

/**
 * Base domain class. Business key = id (used in equals, hashCode, compareTo).
 * A plain FitnessMember is a BASIC or STANDARD member; the other types are subclasses.
 */
public class FitnessMember implements Comparable<FitnessMember> {
    private final String id;
    private String name;
    private int age;
    private MembershipType type;
    private double monthlyFee;

    public FitnessMember(String id, String name, int age, MembershipType type, double monthlyFee) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id cannot be empty");
        this.id = id;
        this.type = Objects.requireNonNull(type, "Type is required");
        setName(name);
        setAge(age);
        setMonthlyFee(monthlyFee);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public MembershipType getType() { return type; }
    public double getMonthlyFee() { return monthlyFee; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 || age > 120) throw new IllegalArgumentException("Wrong age: " + age);
        this.age = age;
    }

    public void setMonthlyFee(double fee) {
        if (fee < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.monthlyFee = fee;
    }

    /** Only a plain member can switch type (BASIC <-> STANDARD); subclasses have a fixed type. */
    public void setType(MembershipType newType) {
        if (getClass() != FitnessMember.class
                || (newType != MembershipType.BASIC && newType != MembershipType.STANDARD))
            throw new IllegalStateException("Type of " + name + " cannot be changed to " + newType);
        this.type = newType;
    }

    /** What the gym really receives per month. Overridden in subclasses (polymorphism). */
    public double getMonthlyPayment() { return monthlyFee; }

    /** Price of renewing for the given number of months. */
    public double renewMembership(int months) {
        if (months <= 0) throw new IllegalArgumentException("Months must be positive");
        return getMonthlyPayment() * months;
    }

    // ----- contracts -----
    @Override
    public final boolean equals(Object o) {
        return this == o || (o instanceof FitnessMember m && id.equals(m.id));
    }

    @Override
    public final int hashCode() { return id.hashCode(); }

    @Override
    public int compareTo(FitnessMember other) { return id.compareTo(other.id); }   // natural order by id

    @Override
    public String toString() { return id + " " + name; }
}
