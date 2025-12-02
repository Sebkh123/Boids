import simulation.FlockSimulation;
import spatial.*;

import java.util.Arrays;

public class Microbench {

    private static final int WIDTH = 1200;
    private static final int HEIGHT = 800;

    // test grid: small → large flock sizes
    private static final int[] BOID_COUNTS = {100, 300, 600, 1000, 2000};

    // number of measurement iterations
    private static final int ITERATIONS = 300;

    // number of warm-up iterations to stabilize JVM
    private static final int WARMUP = 80;

    private static final double RADIUS = 60;

    // number of repeated trials (to reduce noise)
    private static final int TRIALS = 5;

    public static void main(String[] args) {

        System.out.println("=== ADVANCED BOIDS SPATIAL INDEX MICROBENCH ===");
        System.out.println("Neighbor radius: " + RADIUS);
        System.out.println("Iterations per trial: " + ITERATIONS);
        System.out.println("Warmup iterations: " + WARMUP);
        System.out.println("Trials: " + TRIALS);
        System.out.println("--------------------------------------------\n");

        SpatialIndex[] indices = {
                new NaiveSpatialIndex(),
                new KDTreeSpatialIndex(),
                new QuadTreeSpatialIndex(WIDTH, HEIGHT),
                new SpatialHashIndex(WIDTH, HEIGHT, RADIUS)
        };

        for (int count : BOID_COUNTS) {

            System.out.println("=== Testing " + count + " boids ===");

            for (SpatialIndex index : indices) {

                double[] trialResults = new double[TRIALS];

                for (int t = 0; t < TRIALS; t++) {
                    trialResults[t] = runBenchmark(index, count);
                }

                double avg = Arrays.stream(trialResults).average().orElse(0.0);
                double stdDev = computeStdDev(trialResults);

                System.out.printf("%-20s  avg = %.4f ms   stddev = %.4f\n",
                        index.getName(), avg, stdDev);
            }

            System.out.println();
        }
    }


    private static double runBenchmark(SpatialIndex index, int boids) {

        // fresh simulation each trial
        FlockSimulation sim = new FlockSimulation(WIDTH, HEIGHT);
        sim.setNeighborRadius(RADIUS);
        sim.setSpatialIndex(index);
        sim.setBoidCount(boids);

        // warm up JVM JIT compilation + cache effects
        for (int i = 0; i < WARMUP; i++) {
            sim.update();
        }

        double sum = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            sim.update();
            sum += sim.getLastIterationTimeMs();
        }

        return sum / ITERATIONS;
    }

    private static double computeStdDev(double[] values) {
        double mean = Arrays.stream(values).average().orElse(0.0);
        double variance = 0.0;

        for (double v : values) {
            variance += (v - mean) * (v - mean);
        }

        variance /= values.length;
        return Math.sqrt(variance);
    }
}
