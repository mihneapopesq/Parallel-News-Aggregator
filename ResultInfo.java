// Container class for processing results (either Key-Value pairs or Key-Count stats)
public class ResultInfo implements Comparable<ResultInfo> {
    public String key;
    public String value;
    public int count;

    // Constructor for mapping phase
    public ResultInfo(String key, String value) {
        this.key = key;
        this.value = value;
        this.count = 0;
    }

    // Constructor for statistics
    public ResultInfo(String key, int count) {
        this.key = key;
        this.value = null;
        this.count = count;
    }

    @Override
    public int compareTo(ResultInfo other) {
        // Priority 1: Count descending (for top statistics)
        if (this.count != other.count) {
            return Integer.compare(other.count, this.count);
        }

        // Priority 2: Key ascending
        int k = this.key.compareTo(other.key);
        if (k != 0) return k;

        // Priority 3: Value ascending (null-safe)
        if (this.value == null && other.value == null) return 0;
        if (this.value == null) return -1;
        if (other.value == null) return 1;
        return this.value.compareTo(other.value);
    }
}