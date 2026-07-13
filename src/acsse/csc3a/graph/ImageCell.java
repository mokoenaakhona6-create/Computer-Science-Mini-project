package acsse.csc3a.graph;

public class ImageCell {
    private final int row;
    private final int column;
    private final int centreX;
    private final int centreY;
    private final double brightness;
    private final double saturation;
    private final double texture;
    private final boolean pothole;
    private final boolean traversable;

    public ImageCell(int row, int column, int centreX, int centreY, double brightness, double saturation,
            double texture, boolean pothole, boolean traversable) {
        this.row = row;
        this.column = column;
        this.centreX = centreX;
        this.centreY = centreY;
        this.brightness = brightness;
        this.saturation = saturation;
        this.texture = texture;
        this.pothole = pothole;
        this.traversable = traversable;
    }

    public String vertexId() {
        return row + ":" + column;
    }

    public int travelPenalty() {
        int penalty = 0;
        penalty += (int) Math.round(Math.abs(brightness - 130) / 8.0);
        penalty += (int) Math.round(saturation * 18.0);
        penalty += (int) Math.round(texture / 4.0);
        if (pothole) {
            penalty += 45;
        }
        return penalty;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getCentreX() {
        return centreX;
    }

    public int getCentreY() {
        return centreY;
    }

    public double getBrightness() {
        return brightness;
    }

    public double getSaturation() {
        return saturation;
    }

    public double getTexture() {
        return texture;
    }

    public boolean isPothole() {
        return pothole;
    }

    public boolean isTraversable() {
        return traversable;
    }
}
