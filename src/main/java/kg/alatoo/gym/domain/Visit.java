package kg.alatoo.gym.domain;

import java.time.LocalDateTime;

/** COMPOSITION: a visit exists only as part of a member (member_id FK, deleted with the member). */
public record Visit(long id, String memberId, LocalDateTime time) { }
