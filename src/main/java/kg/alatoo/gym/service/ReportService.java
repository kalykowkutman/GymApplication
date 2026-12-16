package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.MembershipType;
import kg.alatoo.gym.domain.ServiceRequest;
import kg.alatoo.gym.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Analytics for the admin dashboard. */
@Service
@Transactional(readOnly = true)
public class ReportService {
    public record TypeRow(MembershipType type, int members, double revenue) { }

    public record Report(List<TypeRow> byType, int totalMembers, double totalRevenue,
                         String mostActiveName, int mostActiveVisits,
                         int trainers, int classes, int waiting, int pendingRequests, int processedRequests) { }

    private final MemberRepository members;
    private final VisitRepository visits;
    private final TrainerRepository trainers;
    private final GroupClassRepository classes;
    private final EntranceQueueRepository entrance;
    private final ServiceRequestRepository requests;

    public ReportService(MemberRepository members, VisitRepository visits, TrainerRepository trainers,
                         GroupClassRepository classes, EntranceQueueRepository entrance,
                         ServiceRequestRepository requests) {
        this.members = members;
        this.visits = visits;
        this.trainers = trainers;
        this.classes = classes;
        this.entrance = entrance;
        this.requests = requests;
    }

    public Report build() {
        List<FitnessMember> all = members.findAll();
        Map<MembershipType, List<FitnessMember>> grouped = new EnumMap<>(MembershipType.class);
        for (FitnessMember m : all) grouped.computeIfAbsent(m.getType(), t -> new ArrayList<>()).add(m);

        List<TypeRow> rows = new ArrayList<>();
        grouped.forEach((type, list) -> rows.add(new TypeRow(type, list.size(),
                list.stream().mapToDouble(FitnessMember::getMonthlyPayment).sum())));   // polymorphic call
        double total = rows.stream().mapToDouble(TypeRow::revenue).sum();

        Map<String, Integer> counts = visits.countAllByMember();
        String activeName = "-";
        int activeVisits = 0;
        for (FitnessMember m : all) {
            int c = counts.getOrDefault(m.getId(), 0);
            if (c > activeVisits) {
                activeVisits = c;
                activeName = m.getName();
            }
        }
        return new Report(rows, all.size(), total, activeName, activeVisits,
                trainers.findAll().size(), classes.findAll().size(), entrance.findAll().size(),
                requests.countByStatus(ServiceRequest.Status.NEW),
                requests.countByStatus(ServiceRequest.Status.DONE) + requests.countByStatus(ServiceRequest.Status.REJECTED));
    }
}
