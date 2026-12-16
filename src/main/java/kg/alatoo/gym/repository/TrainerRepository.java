package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository {
    void insert(Trainer trainer);
    void update(Trainer trainer);
    boolean deleteById(String license);
    Optional<Trainer> findById(String license);
    List<Trainer> findAll();
}
