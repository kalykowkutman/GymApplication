package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.GroupClass;
import kg.alatoo.gym.exception.BusinessRuleException;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.repository.GroupClassRepository;
import kg.alatoo.gym.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Group classes and the N:M enrollment rules. */
@Service
@Transactional
public class ClassService {
    private final GroupClassRepository classes;
    private final MemberRepository members;

    public ClassService(GroupClassRepository classes, MemberRepository members) {
        this.classes = classes;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public GroupClass get(String id) {
        return classes.findById(id).orElseThrow(() -> new EntityNotFoundException("Class " + id + " not found"));
    }

    /** All classes; memberId (may be null) marks the classes this member is enrolled in. */
    @Transactional(readOnly = true)
    public List<ClassInfo> list(String memberId) {
        return classes.findAll().stream()
                .map(c -> new ClassInfo(c, classes.countParticipants(c.getId()),
                        memberId != null && classes.isEnrolled(memberId, c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FitnessMember> participants(String classId) {
        get(classId);
        return classes.findParticipants(classId);
    }

    public GroupClass create(String title, Integer capacity) {
        if (capacity == null) throw new IllegalArgumentException("Capacity is required");
        GroupClass c = new GroupClass(nextId(), title, capacity);
        classes.insert(c);
        return c;
    }

    public void update(String id, String title, Integer capacity) {
        if (capacity == null) throw new IllegalArgumentException("Capacity is required");
        GroupClass c = get(id);
        int taken = classes.countParticipants(id);
        if (capacity < taken)
            throw new BusinessRuleException("Capacity cannot be lower than the " + taken + " enrolled participants");
        c.setTitle(title);
        c.setCapacity(capacity);
        classes.update(c);
    }

    public void delete(String id) {
        if (!classes.deleteById(id)) throw new EntityNotFoundException("Class " + id + " not found");
    }

    public void enroll(String memberId, String classId) {
        if (!members.existsById(memberId)) throw new EntityNotFoundException("Member " + memberId + " not found");
        GroupClass c = get(classId);
        if (classes.isEnrolled(memberId, classId))
            throw new BusinessRuleException("You are already in " + c.getTitle());
        if (classes.countParticipants(classId) >= c.getCapacity())
            throw new BusinessRuleException(c.getTitle() + " is full");
        classes.addEnrollment(memberId, classId);
    }

    public void leave(String memberId, String classId) {
        if (!classes.removeEnrollment(memberId, classId))
            throw new BusinessRuleException("Member " + memberId + " is not enrolled in class " + classId);
    }

    private String nextId() {
        int max = classes.findAll().stream()
                .map(GroupClass::getId)
                .filter(s -> s.matches("C\\d+"))
                .mapToInt(s -> Integer.parseInt(s.substring(1)))
                .max().orElse(0);
        return String.format("C%02d", max + 1);
    }
}
