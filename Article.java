import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

// Represents the data structure of a single news article
// This class is used by the Jackson library to map JSON data directly into a Java object
@JsonIgnoreProperties(ignoreUnknown = true) // Tells Jackson to ignore any fields in the JSON that are not defined below
public class Article {

    // These public fields must match the JSON keys exactly for automatic mapping
    public String uuid;
    public String title;
    public String author;
    public String url;
    public String text;
    public String published;
    public String language;
    public List<String> categories;

    public Article() {}

    // Helper method to format the specific string required for the "most_recent_article" report
    // Returns a string in the format: "<date> <url>"
    public String getFormattedDateAndUrl() {
        // We use checks here to handle potential null values safely and avoid crashes
        String pub = (this.published != null) ? this.published : "-";
        String u = (this.url != null) ? this.url : "-";

        return pub + " " + u;
    }
}