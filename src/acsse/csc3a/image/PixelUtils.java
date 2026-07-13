package acsse.csc3a.image;

import java.awt.Color;
import java.awt.image.BufferedImage;

public final class PixelUtils {
    private PixelUtils() {
    }

    public static double averageBrightness(BufferedImage image, int startX, int startY, int width, int height) {
        double total = 0;
        int count = 0;
        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                Color color = new Color(image.getRGB(x, y));
                total += (color.getRed() + color.getGreen() + color.getBlue()) / 3.0;
                count++;
            }
        }
        return count == 0 ? 0 : total / count;
    }

    public static double averageSaturation(BufferedImage image, int startX, int startY, int width, int height) {
        double total = 0;
        int count = 0;
        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                Color color = new Color(image.getRGB(x, y));
                float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
                total += hsb[1];
                count++;
            }
        }
        return count == 0 ? 0 : total / count;
    }

    public static double localTexture(BufferedImage image, int startX, int startY, int width, int height) {
        double brightness = averageBrightness(image, startX, startY, width, height);
        double sum = 0;
        int count = 0;
        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                Color color = new Color(image.getRGB(x, y));
                double pixel = (color.getRed() + color.getGreen() + color.getBlue()) / 3.0;
                sum += Math.abs(pixel - brightness);
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    public static boolean isRoadLike(double brightness, double saturation, double texture) {
        return brightness >= 75 && brightness <= 210 && saturation <= 0.30 && texture <= 34;
    }

    public static boolean isPotholeLike(double brightness, double saturation, double texture) {
        return brightness <= 110 && saturation <= 0.42 && texture >= 18;
    }
}
