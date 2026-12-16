package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.FitnessMember;

import java.util.List;
import java.util.Optional;

/** FIFO queue at the gym entrance. */
public interface EntranceQueueRepository {
    boolean offer(String memberId);                 // false if already waiting
    Optional<FitnessMember> poll();                 // removes and returns the first in line
    List<FitnessMember> findAll();                  // in arrival order
    boolean isWaiting(String memberId);
}
