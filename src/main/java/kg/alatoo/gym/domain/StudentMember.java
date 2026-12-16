package kg.alatoo.gym.domain;

public class StudentMember extends FitnessMember {
    private String university;
    private double discount;   // percent

    public StudentMember(String id, String name, int age, double fee, String university, double discount) {
        super(id, name, age, MembershipType.STUDENT, fee);
        setUniversity(university);
        setDiscount(discount);
    }

    public String getUniversity() { return university; }
    public double getDiscount() { return discount; }

    public void setUniversity(String university) {
        if (university == null || university.isBlank()) throw new IllegalArgumentException("University cannot be empty");
        this.university = university.trim();
    }

    public void setDiscount(double discount) {
        if (discount < 0 || discount > 100) throw new IllegalArgumentException("Discount must be 0..100");
        this.discount = discount;
    }

    @Override
    public double getMonthlyPayment() { return getMonthlyFee() * (1 - discount / 100); }
}
