package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.GroupClass;

import java.util.List;
import java.util.Optional;

/** Group classes and the N:M enrollment relation. */
public interface GroupClassRepository {
    void insert(GroupClass groupClass);
    void update(GroupClass groupClass);
    boolean deleteById(String id);
    Optional<GroupClass> findById(String id);
    List<GroupClass> findAll();

    void addEnrollment(String memberId, String classId);
    boolean removeEnrollment(String memberId, String classId);
    boolean isEnrolled(String memberId, String classId);
    int countParticipants(String classId);
    List<FitnessMember> findParticipants(String classId);
    List<GroupClass> findClassesOfMember(String memberId);
}
