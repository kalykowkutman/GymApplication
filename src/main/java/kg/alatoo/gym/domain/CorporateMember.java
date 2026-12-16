package kg.alatoo.gym.domain;

public class CorporateMember extends FitnessMember {
    private String company;
    private int employees;

    public CorporateMember(String id, String name, int age, double fee, String company, int employees) {
        super(id, name, age, MembershipType.CORPORATE, fee);
        setCompany(company);
        setEmployees(employees);
    }

    public String getCompany() { return company; }
    public int getEmployees() { return employees; }

    public void setCompany(String company) {
        if (company == null || company.isBlank()) throw new IllegalArgumentException("Company cannot be empty");
        this.company = company.trim();
    }

    public void setEmployees(int employees) {
        if (employees <= 0) throw new IllegalArgumentException("Employees must be positive");
        this.employees = employees;
    }

    public void addEmployees(int count) {
        if (count <= 0) throw new IllegalArgumentException("Employees must be positive");
        employees += count;
    }

    @Override
    public double getMonthlyPayment() { return getMonthlyFee() * employees; }   // company pays for everyone
}
