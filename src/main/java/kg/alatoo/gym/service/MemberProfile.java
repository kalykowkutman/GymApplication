package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.*;

import java.util.List;

/** Everything shown on a member's page, collected by MemberService. */
public record MemberProfile(FitnessMember member,
                            List<Visit> visits,
                            int visitsCount,
                            List<GroupClass> classes,
                            Trainer trainer,
                            int loyaltyBonus,
                            boolean waitingAtEntrance,
                            List<ServiceRequest> requests) { }
