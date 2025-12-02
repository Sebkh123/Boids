package behavior;

import model.Boid;
import simulation.Forces;
import simulation.Vector2D;

import java.util.List;

public interface BehaviorStrategy {
    Forces calculateForces(Boid boid, List<Boid> neighbors);
}