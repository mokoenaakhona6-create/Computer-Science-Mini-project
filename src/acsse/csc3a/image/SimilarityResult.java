package acsse.csc3a.image;

public class SimilarityResult {
    private final double similarityScore;
    private final String summary;

    public SimilarityResult(double similarityScore, String summary) {
        this.similarityScore = similarityScore;
        this.summary = summary;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }

    public String getSummary() {
        return summary;
    }
}
