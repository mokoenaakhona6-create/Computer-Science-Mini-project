package acsse.csc3a.graph;

import java.awt.image.BufferedImage;

import acsse.csc3a.image.PixelUtils;
import acsse.csc3a.structures.HashMapDS;
import acsse.csc3a.structures.SimpleMap;
import acsse.csc3a.utils.Constants;

public class GraphBuilder {

	public ImageGraph buildFromImage(BufferedImage image) {
		int cellSize = Constants.recommendedCellSize(image.getWidth(), image.getHeight());
		int columns = Math.max(1, image.getWidth() / cellSize);
		int rows = Math.max(1, image.getHeight() / cellSize);

		Graph graph = new Graph();
		ImageCell[][] cells = new ImageCell[rows][columns];
		SimpleMap<String, ImageCell> lookup = new HashMapDS<>();

		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < columns; c++) {
				ImageCell cell = createCell(image, r, c, cellSize);
				cells[r][c] = cell;
				lookup.put(cell.vertexId(), cell);
				if (cell.isTraversable()) {
					graph.addVertex(cell.vertexId());
				}
			}
		}

		int[] delta = { -1, 0, 1 };
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < columns; c++) {
				ImageCell source = cells[r][c];
				if (!source.isTraversable()) {
					continue;
				}
				for (int dr = -1; dr <= 1; dr++) {
					for (int dc = -1; dc <= 1; dc++) {
						if (dr == 0 && dc == 0) {
							continue;
						}
						int nextRow = r + dr;
						int nextColumn = c + dc;
						if (nextRow < 0 || nextRow >= rows || nextColumn < 0 || nextColumn >= columns) {
							continue;
						}
						ImageCell target = cells[nextRow][nextColumn];
						if (!target.isTraversable()) {
							continue;
						}
						int distanceCost = (dr == 0 || dc == 0) ? 10 : 14;
						int weight = distanceCost + source.travelPenalty() + target.travelPenalty();
						graph.addEdge(source.vertexId(), target.vertexId(), weight);
					}
				}
			}
		}

		return new ImageGraph(image, graph, cells, lookup, cellSize);
	}

	private ImageCell createCell(BufferedImage image, int row, int column, int cellSize) {
		int x = column * cellSize;
		int y = row * cellSize;
		int width = Math.min(cellSize, image.getWidth() - x);
		int height = Math.min(cellSize, image.getHeight() - y);

		double brightness = PixelUtils.averageBrightness(image, x, y, width, height);

		double saturation = PixelUtils.averageSaturation(image, x, y, width, height);
		double texture = PixelUtils.localTexture(image, x, y, width, height);
		boolean pothole = PixelUtils.isPotholeLike(brightness, saturation, texture);
		boolean roadLike = PixelUtils.isRoadLike(brightness, saturation, texture);
		boolean traversable = roadLike || (brightness > 60 && saturation < 0.45 && texture < 42);
		int centreX = x + (width / 2);
		int centreY = y + (height / 2);

		return new ImageCell(row, column, centreX, centreY, brightness, saturation, texture, pothole, traversable);
	}
}
