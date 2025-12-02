package behavior;

import model.Boid;
import simulation.Forces;
import simulation.Vector2D;

import java.util.List;

public class FlockBehavior implements BehaviorStrategy {

    private final FlockWeights weights;

    public FlockBehavior(FlockWeights weights) {
        this.weights = weights;
    }

    @Override
    public Forces calculateForces(Boid boid, List<Boid> neighbors) {

        if (neighbors.isEmpty()) {
            return Forces.zero();
        }

        Vector2D separation = calculateSeparation(boid, neighbors)
                .scale(weights.separation());

        Vector2D alignment = calculateAlignment(neighbors)
                .scale(weights.alignment());

        Vector2D cohesion = calculateCohesion(boid, neighbors)
                .scale(weights.cohesion());

        return new Forces(separation, alignment, cohesion);
    }

    private Vector2D calculateSeparation(Boid self, List<Boid> neighbors) {
        double sx = 0, sy = 0;

        for (Boid b : neighbors) {
            double dx = self.getX() - b.getX();
            double dy = self.getY() - b.getY();

            sx += dx;
            sy += dy;
        }

        return new Vector2D(sx, sy);
    }

    private Vector2D calculateAlignment(List<Boid> neighbors) {
        double ax = 0, ay = 0;

        for (Boid b : neighbors) {
            ax += b.getDx();
            ay += b.getDy();
        }

        ax /= neighbors.size();
        ay /= neighbors.size();

        return new Vector2D(ax, ay);
    }

    private Vector2D calculateCohesion(Boid self, List<Boid> neighbors) {
        double cx = 0, cy = 0;

        for (Boid b : neighbors) {
            cx += b.getX();
            cy += b.getY();
        }

        cx /= neighbors.size();
        cy /= neighbors.size();

        return new Vector2D(cx - self.getX(), cy - self.getY());
    }
}
