package kg.alatoo.gym.domain;

/** N:M with FitnessMember (stored in the enrollment join table). */
public class GroupClass {
    private final String id;                 // business key
    private String title;
    private int capacity;

    public GroupClass(String id, String title, int capacity) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Class id cannot be empty");
        this.id = id.trim();
        setTitle(title);
        setCapacity(capacity);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getCapacity() { return capacity; }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be empty");
        this.title = title.trim();
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
    }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof GroupClass c && id.equals(c.id)); }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() { return title + " (" + capacity + ")"; }
}
