package acsse.csc3a.path_finding;

public record PathState(String vertex, int distance) implements Comparable<PathState> {
    @Override
    public int compareTo(PathState other) {
        return Integer.compare(distance, other.distance);
    }
}
