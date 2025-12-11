package org.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class State {

    public final List<Tube> tubes;

    public State(List<Tube> tubes) {
        this.tubes = tubes;
    }

    public State copy() {
        List<Tube> copy = new ArrayList<>();
        for (Tube t : tubes) copy.add(t.copy());
        return new State(copy);
    }

    public void pour(int from, int to) {
        Tube source = tubes.get(from);
        Tube dest = tubes.get(to);

        String color = source.top();
        int streak = 0;

        for (int i = source.drops.size() - 1; i >= 0; i--) {
            if (source.drops.get(i).equals(color)) streak++;
            else break;
        }

        int space = dest.capacity - dest.drops.size();
        int toMove = Math.min(space, streak);

        for (int i = 0; i < toMove; i++)
            dest.drops.add(source.drops.remove(source.drops.size() - 1));
    }

    public boolean isFinal() {
        for (Tube t : tubes) {
            if (t.isEmpty()) continue;

            if (t.drops.size() != t.capacity)
                return false;

            String color = t.drops.get(0);
            for (String d : t.drops)
                if (!d.equals(color))
                    return false;
        }
        return true;
    }

    public String getCanonicalForm() {
        List<String> normalized = new ArrayList<>();

        for (Tube t : tubes) {
            if (t.isEmpty()) normalized.add("EMPTY");
            else normalized.add(String.join(",", t.drops));
        }

        Collections.sort(normalized);
        return String.join("|", normalized);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof State)) return false;
        return this.getCanonicalForm().equals(((State) o).getCanonicalForm());
    }

    @Override
    public int hashCode() {
        return getCanonicalForm().hashCode();
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (Tube t : tubes) {
            if (t.isEmpty()) out.append("EMPTY");
            else out.append(String.join(" ", t.drops));
            out.append(System.lineSeparator());
        }
        return out.toString().trim();
    }
}
