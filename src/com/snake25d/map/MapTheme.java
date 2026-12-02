package com.snake25d.map;

import java.awt.Color;

public record MapTheme(
        Color backdrop,
        Color boardShadow,
        Color boardFrame,
        Color floorLight,
        Color floorDark,
        Color wallTop,
        Color wallSide,
        Color accent,
        Color snakeHead,
        Color snakeBody,
        Color snakeBelly
) {
}
