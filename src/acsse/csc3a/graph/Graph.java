package acsse.csc3a.graph;

import acsse.csc3a.structures.ArrayListDS;
import acsse.csc3a.structures.HashMapDS;
import acsse.csc3a.structures.SimpleList;
import acsse.csc3a.structures.SimpleMap;

public class Graph {
	private final SimpleMap<String, SimpleList<Node>> adjacencyList = new HashMapDS<>();

	public void addVertex(String vertex) {
		if (!adjacencyList.containsKey(vertex)) {
			adjacencyList.put(vertex, new ArrayListDS<>());
		}
	}

	public boolean containsVertex(String vertex) {
		return adjacencyList.containsKey(vertex);
	}

	public void removeVertex(String vertex) {
		adjacencyList.remove(vertex);
		SimpleList<String> vertices = adjacencyList.keys();
		for (int i = 0; i < vertices.size(); i++) {
			SimpleList<Node> edges = adjacencyList.get(vertices.get(i));
			for (int j = 0; j < edges.size(); j++) {
				if (edges.get(j).getName().equals(vertex)) {
					edges.removeAt(j);
					j--;
				}
			}
		}
	}

	public void addEdge(String source, String destination, int weight) {
		if (weight < 0) {
			System.out.println("Weight cant be negative");
			return;
		}

		addVertex(source);
		addVertex(destination);

		SimpleList<Node> edges = adjacencyList.get(source);
		for (int i = 0; i < edges.size(); i++) {
			if (edges.get(i).getName().equals(destination)) {
				edges.set(i, new Node(destination, weight));
				return;
			}
		}
		edges.add(new Node(destination, weight));
	}

	public void removeEdge(String source, String destination) {
		SimpleList<Node> edges = adjacencyList.get(source);
		if (edges != null) {
			for (int i = 0; i < edges.size(); i++) {
				if (edges.get(i).getName().equals(destination)) {
					edges.removeAt(i);
					return;
				}
			}
		}
	}

	public SimpleList<Node> getNeighbours(String vertex) {
		if (adjacencyList.containsKey(vertex)) {

			return adjacencyList.get(vertex);
		}
		return new ArrayListDS<Node>();
	}

	public int edgeCount() {
		int total = 0;
		SimpleList<String> vertices = adjacencyList.keys();
		for (int i = 0; i < vertices.size(); i++) {
			String vertex = vertices.get(i);
			total = total + adjacencyList.get(vertex).size();
		}
		return total;
	}

	public SimpleList<String> vertexSet() {
		return adjacencyList.keys();
	}
}
