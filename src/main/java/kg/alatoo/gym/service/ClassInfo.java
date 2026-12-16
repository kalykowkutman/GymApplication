package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.GroupClass;

/** A group class with its current fill level (and whether the viewing member is enrolled). */
public record ClassInfo(GroupClass groupClass, int taken, boolean enrolled) {
    public boolean full() { return taken >= groupClass.getCapacity(); }
    public int free() { return Math.max(0, groupClass.getCapacity() - taken); }
}
