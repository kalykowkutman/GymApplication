package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.PremiumMember;
import kg.alatoo.gym.domain.Trainer;
import kg.alatoo.gym.exception.DuplicateEntityException;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.repository.MemberRepository;
import kg.alatoo.gym.repository.TrainerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrainerService {
    private final TrainerRepository trainers;
    private final MemberRepository members;
    private final MemberService memberService;

    public TrainerService(TrainerRepository trainers, MemberRepository members, MemberService memberService) {
        this.trainers = trainers;
        this.members = members;
        this.memberService = memberService;
    }

    @Transactional(readOnly = true)
    public Trainer get(String license) {
        return trainers.findById(license)
                .orElseThrow(() -> new EntityNotFoundException("Trainer " + license + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Trainer> findAll() {
        return trainers.findAll();
    }

    @Transactional(readOnly = true)
    public List<TrainerInfo> list() {
        return trainers.findAll().stream()
                .map(t -> new TrainerInfo(t, members.findByTrainer(t.getLicense())))
                .toList();
    }

    public void create(String license, String name, String specialization) {
        Trainer t = new Trainer(license, name, specialization);
        if (trainers.findById(t.getLicense()).isPresent())
            throw new DuplicateEntityException("Trainer " + t.getLicense() + " already exists");
        trainers.insert(t);
    }

    public void update(String license, String name, String specialization) {
        Trainer t = get(license);
        t.setName(name);
        t.setSpecialization(specialization);
        trainers.update(t);
    }

    /** Clients stay in the gym: their trainer is set to NULL by the database (ON DELETE SET NULL). */
    public void delete(String license) {
        if (!trainers.deleteById(license)) throw new EntityNotFoundException("Trainer " + license + " not found");
    }

    /** Assigns a trainer to a Premium member; a blank license removes the trainer. */
    public void assign(String memberId, String license) {
        PremiumMember p = memberService.getPremium(memberId);
        if (license == null || license.isBlank()) {
            p.setTrainerLicense(null);
        } else {
            p.setTrainerLicense(get(license).getLicense());
        }
        members.update(p);
    }
}
