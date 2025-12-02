package model;

import behavior.BehaviorStrategy;
import behavior.FlockBehavior;
import behavior.FlockWeights;

import java.awt.*;
import java.util.List;

import static javax.swing.text.html.HTML.Tag.BIG;

public class Boid {

    private double x;
    private double y;
    private double dx;
    private double dy;
    private double angle;

    private BehaviorStrategy strategy;
    private BoidType type;

    private int id;
    private static int nextId = 0;

    // --- FULL constructor (used internally) ---
    public Boid(double x, double y, double angle, BoidType type, BehaviorStrategy strategy) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.type = type;
        this.strategy = strategy;

        this.dx = Math.cos(angle);
        this.dy = Math.sin(angle);

        this.id = nextId++;
    }

    // --- Constructor required by FlockSimulation ---
    public Boid(int id, double x, double y, BoidType type) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.type = type;

        this.angle = Math.random() * Math.PI * 2;
        this.dx = Math.cos(angle);
        this.dy = Math.sin(angle);

        // default flock strategy
        this.strategy = new FlockBehavior(new FlockWeights(1, 1, 1));
    }

    public void update(List<Boid> neighbors, int width, int height) {

        var forces = strategy.calculateForces(this, neighbors);

        dx += forces.separation().x() + forces.alignment().x() + forces.cohesion().x();
        dy += forces.separation().y() + forces.alignment().y() + forces.cohesion().y();

        x += dx;
        y += dy;

        if (x < 0) x += width;
        if (x >= width) x -= width;
        if (y < 0) y += height;
        if (y >= height) y -= height;
    }

    public int getId()        { return id; }
    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getDx()     { return dx; }
    public double getDy()     { return dy; }
    public double getAngle()  { return angle; }
    public BoidType getType() { return type; }

    public void render(Graphics2D g) {

        int size = type.getSize();

        // Set fill color based on type
        g.setColor(type.getColor());

        double angle = Math.atan2(dy, dx);

        int x1 = (int) x;
        int y1 = (int) y;

        int x2 = (int) (x1 - Math.cos(angle + 0.5) * size);
        int y2 = (int) (y1 - Math.sin(angle + 0.5) * size);

        int x3 = (int) (x1 - Math.cos(angle - 0.5) * size);
        int y3 = (int) (y1 - Math.sin(angle - 0.5) * size);

        int[] xs = { x1, x2, x3 };
        int[] ys = { y1, y2, y3 };

        // Fill triangle
        g.fillPolygon(xs, ys, 3);

        // Outline for visibility
        g.setColor(Color.BLACK);
        g.drawPolygon(xs, ys, 3);
    }


    public Color getColor() {
        return switch (type) {
            case STANDARD -> Color.WHITE;
            case AVOIDANCE -> Color.RED;
            case BIG -> Color.YELLOW;
        };
    }



}
