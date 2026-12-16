package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.MembershipType;

import java.util.List;
import java.util.Optional;

/** Abstraction of member persistence (CRUD + queries). */
public interface MemberRepository {
    void insert(FitnessMember member);
    void update(FitnessMember member);
    boolean deleteById(String id);
    Optional<FitnessMember> findById(String id);
    List<FitnessMember> findAll();
    List<FitnessMember> findByType(MembershipType type);
    boolean existsById(String id);
    List<String> findAllIds();
    int countByTrainer(String license);
    List<FitnessMember> findByTrainer(String license);
}
