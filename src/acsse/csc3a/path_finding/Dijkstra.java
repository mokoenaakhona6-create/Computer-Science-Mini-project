package acsse.csc3a.path_finding;

import acsse.csc3a.graph.Graph;
import acsse.csc3a.graph.Node;
import acsse.csc3a.structures.ArrayListDS;
import acsse.csc3a.structures.HashMapDS;
import acsse.csc3a.structures.SimpleList;
import acsse.csc3a.structures.SimpleMap;

public class Dijkstra {

	// Find shortest distance from start to all nodes
	public SimpleMap<String, Integer> shortestDistances(Graph graph, String start) {

		SimpleMap<String, Integer> distances = new HashMapDS<>();

		SimpleList<String> vertices = graph.vertexSet();

		// Set all distances to very large number first
		for (int i = 0; i < vertices.size(); i++) {
			distances.put(vertices.get(i), Integer.MAX_VALUE);
		}

		// Distance to start is 0
		distances.put(start, 0);

		MinHeap queue = new MinHeap();
		queue.offer(new PathState(start, 0));

		while (!queue.isEmpty()) {

			PathState current = queue.poll();

			int currentDistance = distances.get(current.vertex());

			// Skip if we already found a better path
			if (current.distance() > currentDistance) {
				continue;
			}

			SimpleList<Node> neighbours = graph.getNeighbours(current.vertex());

			for (int i = 0; i < neighbours.size(); i++) {

				Node neighbour = neighbours.get(i);

				int newDistance = current.distance() + neighbour.getWeight();

				Integer oldDistance = distances.get(neighbour.getName());

				if (newDistance < oldDistance) {
					distances.put(neighbour.getName(), newDistance);
					queue.offer(new PathState(neighbour.getName(), newDistance));
				}
			}
		}

		return distances;
	}

	// Find actual shortest path from start to end
	public SimpleList<String> shortestPath(Graph graph, String start, String end) {

		if (!graph.containsVertex(start) || !graph.containsVertex(end)) {
			return new ArrayListDS<>();
		}

		SimpleMap<String, Integer> distances = new HashMapDS<>();
		SimpleMap<String, String> previous = new HashMapDS<>();

		SimpleList<String> vertices = graph.vertexSet();

		// Set all distances to infinity
		for (int i = 0; i < vertices.size(); i++) {
			distances.put(vertices.get(i), Integer.MAX_VALUE);
		}

		distances.put(start, 0);

		MinHeap queue = new MinHeap();
		queue.offer(new PathState(start, 0));

		while (!queue.isEmpty()) {

			PathState current = queue.poll();

			if (current.vertex().equals(end)) {
				break;
			}

			SimpleList<Node> neighbours = graph.getNeighbours(current.vertex());

			for (int i = 0; i < neighbours.size(); i++) {

				Node neighbour = neighbours.get(i);

				int newDistance = current.distance() + neighbour.getWeight();

				Integer oldDistance = distances.get(neighbour.getName());

				if (newDistance < oldDistance) {

					distances.put(neighbour.getName(), newDistance);
					previous.put(neighbour.getName(), current.vertex());

					queue.offer(new PathState(neighbour.getName(), newDistance));
				}
			}
		}

		// Rebuild path from end to start
		SimpleList<String> path = new ArrayListDS<>();
		String current = end;

		while (current != null) {
			path.add(current);
			current = previous.get(current);
		}

		// Reverse path (because we built it backwards)
		SimpleList<String> finalPath = new ArrayListDS<>();

		for (int i = path.size() - 1; i >= 0; i--) {
			finalPath.add(path.get(i));
		}

		return finalPath;
	}
}