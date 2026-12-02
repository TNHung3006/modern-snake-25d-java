package com.snake25d.map;

import com.snake25d.model.GridPoint;

import java.util.Objects;
import java.util.Optional;

public record PortalPair(GridPoint portalA, GridPoint portalB) {
    public PortalPair {
        Objects.requireNonNull(portalA, "portalA");
        Objects.requireNonNull(portalB, "portalB");
        if (portalA.equals(portalB)) {
            throw new IllegalArgumentException("Portal endpoints must be distinct");
        }
    }

    public Optional<GridPoint> destinationFor(GridPoint entry) {
        if (portalA.equals(entry)) {
            return Optional.of(portalB);
        }
        if (portalB.equals(entry)) {
            return Optional.of(portalA);
        }
        return Optional.empty();
    }

    public boolean contains(GridPoint point) {
        return portalA.equals(point) || portalB.equals(point);
    }
}
