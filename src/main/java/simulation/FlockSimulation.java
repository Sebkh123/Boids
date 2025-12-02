package simulation;

import behavior.BehaviorStrategy;
import behavior.FlockBehavior;
import behavior.FlockWeights;
import model.Boid;
import model.BoidType;
import spatial.NaiveSpatialIndex;
import spatial.SpatialIndex;

import java.util.ArrayList;
import java.util.List;

public class FlockSimulation {

    private final List<Boid> boids;
    private SpatialIndex spatialIndex;
    private final int width;
    private final int height;
    private double neighborRadius = 50.0;
    private double lastIterationTimeMs = 0;

    public FlockSimulation(int width, int height) {
        this.width = width;
        this.height = height;
        this.boids = new ArrayList<>();
        this.spatialIndex = new NaiveSpatialIndex();
    }

    public void setSpatialIndex(SpatialIndex spatialIndex) {
        this.spatialIndex = spatialIndex;
    }


    public void addBoid() {
        BoidType[] types = BoidType.values();
        BoidType randomType = types[(int) (Math.random() * types.length)];
        addBoid(randomType);
    }


    public void addBoid(BoidType type) {

        double x = Math.random() * width;
        double y = Math.random() * height;
        double angle = Math.random() * Math.PI * 2;

        BehaviorStrategy strategy = new FlockBehavior(
                new FlockWeights(1.0, 1.0, 1.0)
        );

        boids.add(new Boid(
                x,
                y,
                angle,
                type,
                strategy
        ));
    }

    public void setBoidCount(int count) {

        // Add until count is reached
        while (boids.size() < count) {
            addBoid();
        }

        // Remove extras
        while (boids.size() > count) {
            boids.remove(boids.size() - 1);
        }

        // Rebuild boids (reset IDs cleanly)
        for (int i = 0; i < boids.size(); i++) {
            Boid oldBoid = boids.get(i);

            double angle = Math.random() * Math.PI * 2;

            BehaviorStrategy strategy = new FlockBehavior(
                    new FlockWeights(1.0, 1.0, 1.0)
            );

            boids.set(i, new Boid(
                    oldBoid.getX(),
                    oldBoid.getY(),
                    angle,
                    oldBoid.getType(),
                    strategy
            ));
        }
    }

    public void update() {

        long startTime = System.nanoTime();

        // Spatial index rebuild
        spatialIndex.clear();
        for (Boid boid : boids) {
            spatialIndex.insert(boid); // OK: NaiveSpatialIndex expects a Boid
        }

        // Update logic
        for (Boid boid : boids) {
            List<Boid> neighbors = spatialIndex.findNeighbors(boid, neighborRadius);
            boid.update(neighbors, width, height);
        }

        long endTime = System.nanoTime();
        lastIterationTimeMs = (endTime - startTime) / 1_000_000.0;
    }

    public List<Boid> getBoids() {
        return boids;
    }

    public String getSpatialIndexName() {
        return spatialIndex.getName();
    }

    public double getLastIterationTimeMs() {
        return lastIterationTimeMs;
    }

    public int getBoidCount() {
        return boids.size();
    }

    public void setNeighborRadius(double radius) {
        this.neighborRadius = radius;
    }

    public double getNeighborRadius() {
        return neighborRadius;
    }

    public int getCountByType(BoidType type) {
        return (int) boids.stream().filter(b -> b.getType() == type).count();
    }
}
