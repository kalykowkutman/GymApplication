package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.exception.BusinessRuleException;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.repository.EntranceQueueRepository;
import kg.alatoo.gym.repository.MemberRepository;
import kg.alatoo.gym.repository.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** FIFO line at the entrance: members arrive, the administrator admits them one by one. */
@Service
@Transactional
public class EntranceService {
    private final EntranceQueueRepository queue;
    private final MemberRepository members;
    private final VisitRepository visits;

    public EntranceService(EntranceQueueRepository queue, MemberRepository members, VisitRepository visits) {
        this.queue = queue;
        this.members = members;
        this.visits = visits;
    }

    public void arrive(String memberId) {
        if (!members.existsById(memberId)) throw new EntityNotFoundException("Member " + memberId + " not found");
        if (!queue.offer(memberId)) throw new BusinessRuleException("You are already in the entrance queue");
    }

    /** Admits the first member in line and registers a visit. Empty if nobody is waiting. */
    public Optional<FitnessMember> admitNext() {
        Optional<FitnessMember> next = queue.poll();
        next.ifPresent(m -> visits.insert(m.getId(), LocalDateTime.now()));
        return next;
    }

    @Transactional(readOnly = true)
    public List<FitnessMember> waiting() {
        return queue.findAll();
    }
}
