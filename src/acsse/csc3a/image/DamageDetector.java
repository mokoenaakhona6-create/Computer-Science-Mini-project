package acsse.csc3a.image;

import java.awt.image.BufferedImage;

import acsse.csc3a.graph.ImageCell;
import acsse.csc3a.graph.ImageGraph;
import acsse.csc3a.structures.ArrayListDS;
import acsse.csc3a.structures.SimpleList;

public class DamageDetector {

    public SimpleList<ImageCell> detectPotholes(ImageGraph imageGraph) {
        SimpleList<ImageCell> potholes = new ArrayListDS<>();
        for (ImageCell[] row : imageGraph.getCells()) {
            for (ImageCell cell : row) {
                if (cell.isPothole()) {
                    potholes.add(cell);
                }
            }
        }
        return potholes;
    }

    public int[][] getDamageMap(BufferedImage image, int cellSize) {
        int rows = Math.max(1, image.getHeight() / cellSize);
        int columns = Math.max(1, image.getWidth() / cellSize);
        int[][] map = new int[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int x = column * cellSize;
                int y = row * cellSize;
                int width = Math.min(cellSize, image.getWidth() - x);
                int height = Math.min(cellSize, image.getHeight() - y);

                double brightness = PixelUtils.averageBrightness(image, x, y, width, height);
                double saturation = PixelUtils.averageSaturation(image, x, y, width, height);
                double texture = PixelUtils.localTexture(image, x, y, width, height);
                map[row][column] = PixelUtils.isPotholeLike(brightness, saturation, texture) ? 1 : 0;
            }
        }

        return map;
    }
}
