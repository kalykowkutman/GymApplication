package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.Trainer;

import java.util.List;

/** A trainer together with the premium members he coaches (1:N). */
public record TrainerInfo(Trainer trainer, List<FitnessMember> clients) { }
