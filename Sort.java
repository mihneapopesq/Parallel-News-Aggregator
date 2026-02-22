import java.util.Comparator;

public class Sort {

    public static class SortByDate implements Comparator<Article> {
        @Override
        public int compare(Article a1, Article a2) {
            String d1 = a1.published != null ? a1.published : "";
            String d2 = a2.published != null ? a2.published : "";

            int res = d2.compareTo(d1);
            if (res == 0) {
                String u1 = a1.uuid != null ? a1.uuid : "";
                String u2 = a2.uuid != null ? a2.uuid : "";
                return u1.compareTo(u2);
            }
            return res;
        }
    }
}