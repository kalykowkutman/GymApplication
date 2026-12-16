package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.Visit;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface VisitRepository {
    void insert(String memberId, LocalDateTime time);
    List<Visit> findByMember(String memberId);
    int countByMember(String memberId);
    /** member id -> number of visits (only members with at least one visit). */
    Map<String, Integer> countAllByMember();
}
