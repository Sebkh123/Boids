package behavior;

import model.Boid;
import simulation.Forces;
import simulation.Vector2D;

import java.util.List;

public class AvoidanceBehavior implements BehaviorStrategy {

    private final FlockBehavior flockBehavior = new FlockBehavior(
            new FlockWeights(1.0, 1.0, 1.0)
    );

    @Override
    public Forces calculateForces(Boid boid, List<Boid> neighbors) {

        // Get normal flock forces
        Forces flock = flockBehavior.calculateForces(boid, neighbors);

        // Additional avoidance
        Vector2D avoidance = calculateNeighborAvoidance(boid, neighbors);

        // Replace separation with combined version
        Vector2D combinedSeparation = flock.separation().add(avoidance);

        return new Forces(
                combinedSeparation,
                flock.alignment(),
                flock.cohesion()
        );
    }

    private Vector2D calculateNeighborAvoidance(Boid boid, List<Boid> neighbors) {

        double steerX = 0;
        double steerY = 0;
        int count = 0;

        double avoidRadius = 50.0;
        double maxAvoidForce = 0.03;
        double avoidBoost = 2.0;

        for (Boid other : neighbors) {

            if (other.getId() == boid.getId()) continue;

            double dx = boid.getX() - other.getX();
            double dy = boid.getY() - other.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance > 0 && distance < avoidRadius) {

                double diffX = dx / distance;
                double diffY = dy / distance;

                steerX += diffX;
                steerY += diffY;
                count++;
            }
        }

        if (count > 0) {

            steerX /= count;
            steerY /= count;

            double mag = Math.sqrt(steerX * steerX + steerY * steerY);
            if (mag > 0) {
                steerX = (steerX / mag) * avoidBoost;
                steerY = (steerY / mag) * avoidBoost;
            }

            // Smooth avoidance with boid's current velocity
            double vx = boid.getDx();
            double vy = boid.getDy();

            steerX -= vx;
            steerY -= vy;

            double force = Math.sqrt(steerX * steerX + steerY * steerY);
            if (force > maxAvoidForce) {
                steerX = (steerX / force) * maxAvoidForce;
                steerY = (steerY / force) * maxAvoidForce;
            }
        }

        return new Vector2D(steerX, steerY);
    }
}
