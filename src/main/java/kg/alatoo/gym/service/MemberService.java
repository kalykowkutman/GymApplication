package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.*;
import kg.alatoo.gym.dto.MemberForm;
import kg.alatoo.gym.exception.BusinessRuleException;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Business rules for members: registration, validation, search, type changes, profile. */
@Service
@Transactional
public class MemberService {
    private final MemberRepository members;
    private final TrainerRepository trainers;
    private final GroupClassRepository classes;
    private final VisitRepository visits;
    private final ServiceRequestRepository requests;
    private final EntranceQueueRepository entrance;

    public MemberService(MemberRepository members, TrainerRepository trainers, GroupClassRepository classes,
                         VisitRepository visits, ServiceRequestRepository requests,
                         EntranceQueueRepository entrance) {
        this.members = members;
        this.trainers = trainers;
        this.classes = classes;
        this.visits = visits;
        this.requests = requests;
        this.entrance = entrance;
    }

    @Transactional(readOnly = true)
    public FitnessMember get(String id) {
        return members.findById(id).orElseThrow(() -> new EntityNotFoundException("Member " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public boolean exists(String id) {
        return id != null && members.existsById(id.trim());
    }

    /** Filter by text/type and sort by id (default), name, age or payment. */
    @Transactional(readOnly = true)
    public List<FitnessMember> search(String text, MembershipType type, String sort) {
        Stream<FitnessMember> stream = members.findAll().stream();
        if (type != null) stream = stream.filter(m -> m.getType() == type);
        if (text != null && !text.isBlank()) {
            String q = text.trim().toLowerCase();
            stream = stream.filter(m -> m.getName().toLowerCase().contains(q) || m.getId().toLowerCase().contains(q));
        }
        Comparator<FitnessMember> order = switch (sort == null ? "id" : sort) {
            case "name" -> Comparator.comparing(FitnessMember::getName, String.CASE_INSENSITIVE_ORDER);
            case "age" -> Comparator.comparingInt(FitnessMember::getAge);
            case "payment" -> Comparator.comparingDouble(FitnessMember::getMonthlyPayment).reversed();
            default -> Comparator.naturalOrder();
        };
        return stream.sorted(order).toList();
    }

    /** Price list used when a customer signs up on his own (fee is not chosen by the customer). */
    public static final Map<MembershipType, Double> PRICES = new EnumMap<>(Map.of(
            MembershipType.BASIC, 2000.0, MembershipType.STANDARD, 3000.0, MembershipType.STUDENT, 4000.0,
            MembershipType.CORPORATE, 3000.0, MembershipType.PREMIUM, 7000.0));
    public static final double STUDENT_DISCOUNT = 25.0;
    public static final int PREMIUM_FREE_SESSIONS = 2;

    /** Self-registration: the gym sets fee, discount and free sessions according to the price list. */
    public FitnessMember signUp(MemberForm form) {
        MembershipType type = form.getType();
        if (type == null) throw new IllegalArgumentException("Membership type is required");
        form.setMonthlyFee(PRICES.get(type));
        form.setDiscount(type == MembershipType.STUDENT ? STUDENT_DISCOUNT : null);
        form.setFreeSessions(type == MembershipType.PREMIUM ? PREMIUM_FREE_SESSIONS : null);
        form.setTrainerLicense(null);
        return register(form);
    }

    public FitnessMember register(MemberForm form) {
        FitnessMember m = build(nextId(), form);
        members.insert(m);
        return m;
    }

    public void update(String id, MemberForm form) {
        FitnessMember m = get(id);
        m.setName(form.getName());
        m.setAge(required(form.getAge(), "Age"));
        m.setMonthlyFee(required(form.getMonthlyFee(), "Monthly fee"));
        if (m instanceof CorporateMember c) {
            c.setCompany(form.getCompany());
            c.setEmployees(required(form.getEmployees(), "Employees"));
        } else if (m instanceof StudentMember s) {
            s.setUniversity(form.getUniversity());
            s.setDiscount(form.getDiscount() == null ? 0 : form.getDiscount());
        } else if (m instanceof PremiumMember p) {
            p.setFreeSessions(form.getFreeSessions() == null ? 0 : form.getFreeSessions());
            p.setTrainerLicense(checkedLicense(form.getTrainerLicense()));
        }
        members.update(m);
    }

    /** Only plain members can switch between BASIC and STANDARD. */
    public void changeType(String id, MembershipType newType) {
        FitnessMember m = get(id);
        m.setType(newType);               // throws IllegalStateException for other types
        members.update(m);
    }

    public void delete(String id) {
        if (!members.deleteById(id)) throw new EntityNotFoundException("Member " + id + " not found");
    }

    /** Price of a renewal; shown to the customer. */
    @Transactional(readOnly = true)
    public double renewalPrice(String id, int months) {
        return get(id).renewMembership(months);
    }

    @Transactional(readOnly = true)
    public MemberProfile profile(String id) {
        FitnessMember m = get(id);
        int count = visits.countByMember(id);
        Trainer trainer = null;
        int bonus = 0;
        if (m instanceof PremiumMember p) {
            if (p.getTrainerLicense() != null) trainer = trainers.findById(p.getTrainerLicense()).orElse(null);
            bonus = p.calculateLoyaltyBonus(count);
        }
        return new MemberProfile(m, visits.findByMember(id), count, classes.findClassesOfMember(id),
                trainer, bonus, entrance.isWaiting(id), requests.findByMember(id));
    }

    // ------------------------------------------------------------------ helpers

    private FitnessMember build(String id, MemberForm f) {
        MembershipType type = f.getType();
        if (type == null) throw new IllegalArgumentException("Membership type is required");
        int age = required(f.getAge(), "Age");
        double fee = required(f.getMonthlyFee(), "Monthly fee");
        return switch (type) {
            case BASIC, STANDARD -> new FitnessMember(id, f.getName(), age, type, fee);
            case STUDENT -> new StudentMember(id, f.getName(), age, fee, f.getUniversity(),
                    f.getDiscount() == null ? 0 : f.getDiscount());
            case CORPORATE -> new CorporateMember(id, f.getName(), age, fee, f.getCompany(),
                    required(f.getEmployees(), "Employees"));
            case PREMIUM -> {
                PremiumMember p = new PremiumMember(id, f.getName(), age, fee,
                        f.getFreeSessions() == null ? 0 : f.getFreeSessions());
                p.setTrainerLicense(checkedLicense(f.getTrainerLicense()));
                yield p;
            }
        };
    }

    private String checkedLicense(String license) {
        if (license == null || license.isBlank()) return null;
        if (trainers.findById(license).isEmpty())
            throw new EntityNotFoundException("Trainer " + license + " not found");
        return license;
    }

    private static <T> T required(T value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    /** M001, M002, ... = highest existing number + 1. */
    private String nextId() {
        int max = members.findAllIds().stream()
                .filter(s -> s.matches("M\\d+"))
                .mapToInt(s -> Integer.parseInt(s.substring(1)))
                .max().orElse(0);
        return String.format("M%03d", max + 1);
    }

    /** Used by services that need to be sure the member is of a type. */
    PremiumMember getPremium(String id) {
        if (get(id) instanceof PremiumMember p) return p;
        throw new BusinessRuleException("Only Premium members can have a trainer");
    }
}
