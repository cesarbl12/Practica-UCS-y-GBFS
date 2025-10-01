
import java.util.List;

public record SearchResult(List<String> path, double cost) {
    public static SearchResult none() {
        return new SearchResult(null, Double.POSITIVE_INFINITY);
    }
}
