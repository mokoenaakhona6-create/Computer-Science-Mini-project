package acsse.csc3a.graph;

import java.awt.Point;
import java.awt.image.BufferedImage;

import acsse.csc3a.structures.ArrayListDS;
import acsse.csc3a.structures.SimpleList;
import acsse.csc3a.structures.SimpleMap;

public class ImageGraph {

	private BufferedImage image;
	private Graph graph;
	private ImageCell[][] cells;
	private SimpleMap<String, ImageCell> lookup;
	private int cellSize;

	// Constructor
	public ImageGraph(BufferedImage image, Graph graph, ImageCell[][] cells, SimpleMap<String, ImageCell> lookup,
			int cellSize) {

		this.image = image;
		this.graph = graph;
		this.cells = cells;
		this.lookup = lookup;
		this.cellSize = cellSize;
	}

	// Get original image
	public BufferedImage getImage() {
		return image;
	}

	// Get graph
	public Graph getGraph() {
		return graph;
	}

	// Get all cells
	public ImageCell[][] getCells() {
		return cells;
	}

	// Get cell size
	public int getCellSize() {
		return cellSize;
	}

	// Find closest usable (traversable) cell
	public ImageCell findNearestTraversable(int x, int y) {

		ImageCell bestCell = null;
		int bestDistance = Integer.MAX_VALUE;

		for (int r = 0; r < cells.length; r++) {

			for (int c = 0; c < cells[r].length; c++) {

				ImageCell cell = cells[r][c];

				if (cell.isTraversable() == false) {
					continue;
				}

				int dx = cell.getCentreX() - x;
				int dy = cell.getCentreY() - y;

				int distance = dx * dx + dy * dy;

				if (distance < bestDistance) {
					bestDistance = distance;
					bestCell = cell;
				}
			}
		}

		return bestCell;
	}

	// Get a cell using its ID
	public ImageCell getCell(String id) {
		return lookup.get(id);
	}

	// Convert path of vertices into screen points
	public SimpleList<Point> toPointPath(SimpleList<String> path) {

		SimpleList<Point> points = new ArrayListDS<>();

		for (int i = 0; i < path.size(); i++) {

			String id = path.get(i);
			ImageCell cell = lookup.get(id);

			if (cell != null) {
				Point p = new Point(cell.getCentreX(), cell.getCentreY());
				points.add(p);
			}
		}

		return points;
	}

	// Get basic statistics about the image graph
	public double[] signature() {

		double totalCells = 0;
		double traversable = 0;
		double potholes = 0;

		double brightnessTotal = 0;
		double textureTotal = 0;
		double degreeTotal = 0;

		for (int r = 0; r < cells.length; r++) {

			for (int c = 0; c < cells[r].length; c++) {

				ImageCell cell = cells[r][c];
				totalCells++;

				brightnessTotal = brightnessTotal + cell.getBrightness();
				textureTotal = textureTotal + cell.getTexture();

				if (cell.isTraversable()) {
					traversable++;

					degreeTotal = degreeTotal + graph.getNeighbours(cell.vertexId()).size();
				}

				if (cell.isPothole()) {
					potholes++;
				}
			}
		}

		double traversableRatio = traversable / totalCells;
		double potholeRatio = potholes / totalCells;

		double averageBrightness = (brightnessTotal / totalCells) / 255.0;
		double averageTexture = (textureTotal / totalCells) / 100.0;

		double averageDegree = 0;
		if (traversable > 0) {
			averageDegree = (degreeTotal / traversable) / 8.0;
		}

		double[] result = new double[5];
		result[0] = traversableRatio;
		result[1] = potholeRatio;
		result[2] = averageBrightness;
		result[3] = averageTexture;
		result[4] = averageDegree;

		return result;
	}
}