package org.task;

import java.util.ArrayList;
import java.util.List;

public class Tube {

    public final int capacity;
    public final List<String> drops;

    public Tube(int capacity, List<String> initial) {
        this.capacity = capacity;
        this.drops = new ArrayList<>(initial);
    }

    public boolean isEmpty() {
        return drops.isEmpty();
    }

    public boolean isFull() {
        return drops.size() == capacity;
    }

    public String top() {
        return isEmpty() ? null : drops.get(drops.size() - 1);
    }

    public Tube copy() {
        return new Tube(capacity, drops);
    }
}
