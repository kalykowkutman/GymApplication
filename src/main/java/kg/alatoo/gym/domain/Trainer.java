package kg.alatoo.gym.domain;

/** 1:N AGGREGATION: a trainer has many premium clients, but clients exist without the trainer. */
public class Trainer {
    private final String license;            // business key
    private String name;
    private String specialization;

    public Trainer(String license, String name, String specialization) {
        if (license == null || license.isBlank()) throw new IllegalArgumentException("License cannot be empty");
        this.license = license.trim();
        setName(name);
        setSpecialization(specialization);
    }

    public String getLicense() { return license; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Trainer name cannot be empty");
        this.name = name.trim();
    }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.isBlank())
            throw new IllegalArgumentException("Specialization cannot be empty");
        this.specialization = specialization.trim();
    }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof Trainer t && license.equals(t.license)); }

    @Override
    public int hashCode() { return license.hashCode(); }

    @Override
    public String toString() { return name + " (" + specialization + ")"; }
}
