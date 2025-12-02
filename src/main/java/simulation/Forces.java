package simulation;

public record Forces(
    Vector2D separation,
    Vector2D alignment,
    Vector2D cohesion
) {
    public Forces() {
        this(Vector2D.ZERO, Vector2D.ZERO, Vector2D.ZERO);
    }

    // A reusable constant zero-force instance
    public static Forces zero() {
        return new Forces(Vector2D.ZERO, Vector2D.ZERO, Vector2D.ZERO);
    }

    // Optional helper: compute total force
    public Vector2D total() {
        return separation.add(alignment).add(cohesion);
    }
}
