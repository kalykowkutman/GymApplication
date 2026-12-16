package kg.alatoo.gym.domain;

public class PremiumMember extends FitnessMember {
    private String trainerLicense;   // N:1 with Trainer (aggregation), null = no trainer
    private int freeSessions;

    public PremiumMember(String id, String name, int age, double fee, int freeSessions) {
        super(id, name, age, MembershipType.PREMIUM, fee);
        setFreeSessions(freeSessions);
    }

    public String getTrainerLicense() { return trainerLicense; }
    public int getFreeSessions() { return freeSessions; }

    public void setTrainerLicense(String trainerLicense) {
        this.trainerLicense = (trainerLicense == null || trainerLicense.isBlank()) ? null : trainerLicense;
    }

    public void setFreeSessions(int freeSessions) {
        if (freeSessions < 0) throw new IllegalArgumentException("Sessions cannot be negative");
        this.freeSessions = freeSessions;
    }

    /** Uses one free personal session. Returns false when there is no trainer or no sessions left. */
    public boolean bookPersonalSession() {
        if (trainerLicense == null || freeSessions == 0) return false;
        freeSessions--;
        return true;
    }

    /** 1 bonus point per 10 visits. */
    public int calculateLoyaltyBonus(int visitsCount) { return visitsCount / 10; }
}
