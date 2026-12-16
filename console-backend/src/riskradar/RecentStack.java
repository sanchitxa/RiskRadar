package riskradar;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * DATA STRUCTURE #2: a stack (LIFO) of recently opened papers, built on ArrayDeque.
 * The paper opened last is shown first. It keeps at most 'capacity' papers.
 */
public class RecentStack {

    private final Deque<Paper> stack = new ArrayDeque<Paper>();
    private final int capacity;

    public RecentStack(int capacity) {
        this.capacity = capacity;
    }

    public void push(Paper p) {
        stack.remove(p);            // opening the same paper again moves it to the top
        stack.push(p);              // push = add on top
        while (stack.size() > capacity) {
            stack.removeLast();     // drop the oldest
        }
    }

    /** Most recent first. */
    public List<Paper> items() {
        return new ArrayList<Paper>(stack);
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
