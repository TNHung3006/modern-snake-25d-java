package com.snake25d.engine;

import com.snake25d.model.Direction;

import java.util.ArrayDeque;
import java.util.Deque;

public final class InputBuffer {
    private static final int MAX_BUFFERED_TURNS = 2;
    private final Deque<Direction> queue = new ArrayDeque<>(MAX_BUFFERED_TURNS);

    public void offer(Direction dir, Direction currentHeading) {
        if (dir == null || queue.size() >= MAX_BUFFERED_TURNS) {
            return;
        }
        Direction reference = queue.isEmpty() ? currentHeading : queue.peekLast();
        if (reference != null && (dir == reference || dir.isOpposite(reference))) {
            return;
        }
        queue.addLast(dir);
    }

    public Direction pollNext(Direction currentHeading) {
        while (!queue.isEmpty()) {
            Direction next = queue.pollFirst();
            if (currentHeading == null || (!next.isOpposite(currentHeading) && next != currentHeading)) {
                return next;
            }
        }
        return currentHeading;
    }

    public void clear() {
        queue.clear();
    }

    public int size() {
        return queue.size();
    }
}
