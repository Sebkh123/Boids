package model;

import java.awt.Color;

public enum BoidType {

    STANDARD(Color.WHITE, 10),
    AVOIDANCE(Color.YELLOW, 20),
    BIG(Color.RED, 14);

    private final Color color;
    private final int size;

    BoidType(Color color, int size) {
        this.color = color;
        this.size = size;
    }

    public Color getColor() {
        return color;
    }

    public int getSize() {
        return size;
    }
}
