package com.snake25d.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Snake {
    private final List<GridPoint> segments;
    private List<GridPoint> previousSegments;
    private Direction direction;

    public Snake(List<GridPoint> initialSegments, Direction initialDirection) {
        if (initialSegments == null || initialSegments.isEmpty()) {
            throw new IllegalArgumentException("initialSegments must not be empty");
        }
        this.segments = new ArrayList<>(initialSegments);
        this.previousSegments = List.copyOf(initialSegments);
        this.direction = Objects.requireNonNull(initialDirection, "initialDirection");
    }

    public GridPoint head() {
        return segments.get(0);
    }

    public GridPoint tail() {
        return segments.get(segments.size() - 1);
    }

    public List<GridPoint> segments() {
        return Collections.unmodifiableList(segments);
    }

    public List<GridPoint> previousSegments() {
        return previousSegments;
    }

    public Direction direction() {
        return direction;
    }

    public void setDirection(Direction dir) {
        if (dir != null) {
            this.direction = dir;
        }
    }

    public boolean occupies(GridPoint point) {
        return segments.contains(point);
    }

    public boolean occupiesExcludingTail(GridPoint point) {
        for (int i = 0; i < segments.size() - 1; i++) {
            if (segments.get(i).equals(point)) {
                return true;
            }
        }
        return false;
    }

    public void advance(GridPoint newHead, boolean grow) {
        List<GridPoint> prevSnapshot = new ArrayList<>(segments.size() + (grow ? 1 : 0));
        prevSnapshot.addAll(segments);
        if (grow) {
            prevSnapshot.add(segments.get(segments.size() - 1));
        }
        this.previousSegments = Collections.unmodifiableList(prevSnapshot);

        segments.add(0, Objects.requireNonNull(newHead, "newHead"));
        if (!grow) {
            segments.remove(segments.size() - 1);
        }
    }

    public int length() {
        return segments.size();
    }
}
