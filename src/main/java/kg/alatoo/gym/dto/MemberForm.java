package kg.alatoo.gym.dto;

import kg.alatoo.gym.domain.*;

/** Data of the member create/edit/sign-up forms. Wrapper types so that "empty field" can be detected. */
public class MemberForm {
    private MembershipType type = MembershipType.STANDARD;
    private String name;
    private Integer age;
    private Double monthlyFee;
    private String company;
    private Integer employees;
    private String university;
    private Double discount;
    private Integer freeSessions;
    private String trainerLicense;

    public static MemberForm from(FitnessMember m) {
        MemberForm f = new MemberForm();
        f.type = m.getType();
        f.name = m.getName();
        f.age = m.getAge();
        f.monthlyFee = m.getMonthlyFee();
        if (m instanceof CorporateMember c) {
            f.company = c.getCompany();
            f.employees = c.getEmployees();
        } else if (m instanceof StudentMember s) {
            f.university = s.getUniversity();
            f.discount = s.getDiscount();
        } else if (m instanceof PremiumMember p) {
            f.freeSessions = p.getFreeSessions();
            f.trainerLicense = p.getTrainerLicense();
        }
        return f;
    }

    public MembershipType getType() { return type; }
    public void setType(MembershipType type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Double getMonthlyFee() { return monthlyFee; }
    public void setMonthlyFee(Double monthlyFee) { this.monthlyFee = monthlyFee; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public Integer getEmployees() { return employees; }
    public void setEmployees(Integer employees) { this.employees = employees; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public Double getDiscount() { return discount; }
    public void setDiscount(Double discount) { this.discount = discount; }
    public Integer getFreeSessions() { return freeSessions; }
    public void setFreeSessions(Integer freeSessions) { this.freeSessions = freeSessions; }
    public String getTrainerLicense() { return trainerLicense; }
    public void setTrainerLicense(String trainerLicense) { this.trainerLicense = trainerLicense; }
}
