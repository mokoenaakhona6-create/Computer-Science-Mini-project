package acsse.csc3a.image;

import java.text.DecimalFormat;

import acsse.csc3a.graph.ImageGraph;

public class SimilarityScorer {
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0.0");

    public SimilarityResult compare(ImageGraph first, ImageGraph second) {
        double[] a = first.signature();
        double[] b = second.signature();
        double distance = 0;

        for (int index = 0; index < a.length; index++) {
            double difference = a[index] - b[index];
            distance += difference * difference;
        }

        double similarity = Math.max(0, 1.0 - Math.sqrt(distance) / Math.sqrt(a.length));
        String summary = buildSummary(similarity, a, b);
        return new SimilarityResult(similarity, summary);
    }

    private String buildSummary(double similarity, double[] first, double[] second) {
        double roadGap = Math.abs(first[0] - second[0]) * 100.0;
        double potholeGap = Math.abs(first[1] - second[1]) * 100.0;

        return "Similarity " + PERCENT_FORMAT.format(similarity * 100.0)
                + "% | Traversable-area gap " + PERCENT_FORMAT.format(roadGap)
                + "% | Pothole-density gap " + PERCENT_FORMAT.format(potholeGap) + "%";
    }
}
