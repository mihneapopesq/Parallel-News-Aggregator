import java.io.*;
import java.util.*;

// Handles final data aggregation and file writing (Thread 0 only).
public class Writer {

    public static void finalizeAndWriteFiles() throws IOException {
        // 1. Process Categories
        Collections.sort(SharedData.globalCatPairs);
        writeGroupedData(SharedData.globalCatPairs);

        // 2. Process Languages
        Collections.sort(SharedData.globalLangPairs);
        writeGroupedData(SharedData.globalLangPairs);

        // 3. Process Keywords (Aggregate counts)
        Collections.sort(SharedData.globalKeywords);
        List<ResultInfo> kwCounts = new LinkedList<>();

        if (!SharedData.globalKeywords.isEmpty()) {
            Iterator<String> it = SharedData.globalKeywords.iterator();
            String curr = it.next();
            int count = 1;
            while (it.hasNext()) {
                String w = it.next();
                if (w.equals(curr)) {
                    count++;
                } else {
                    kwCounts.add(new ResultInfo(curr, count));
                    curr = w;
                    count = 1;
                }
            }
            kwCounts.add(new ResultInfo(curr, count));
        }
        Collections.sort(kwCounts); // Sort by count desc

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("keywords_count.txt"))) {
            for (ResultInfo kc : kwCounts) {
                bw.write(kc.key + " " + kc.count);
                bw.newLine();
            }
        }

        // 4. Write global list and reports
        writeAllArticles();
        generateAndSaveReports(kwCounts);
    }

    private static void generateAndSaveReports(List<ResultInfo> keywordStats) throws IOException {
        List<String> reportLines = new LinkedList<>();

        reportLines.add("duplicates_found - " + SharedData.duplicatesFound);
        reportLines.add("unique_articles - " + SharedData.validArticles.size());
        reportLines.add("best_author - " + getAuthorStats());
        reportLines.add("top_language - " + getLanguageStats());
        reportLines.add("top_category - " + getCategoryStats());
        reportLines.add("most_recent_article - " + getRecentArticleStats());
        reportLines.add("top_keyword_en - " + getKeywordStats(keywordStats));

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("reports.txt"))) {
            for (String line : reportLines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private static String getAuthorStats() {
        List<String> extraction = new LinkedList<>();
        for (Article a : SharedData.validArticles) {
            if (a.author != null) extraction.add(a.author);
        }
        ResultInfo info = Utils.getTopEntity(extraction);
        return info.key + " " + info.count;
    }

    private static String getLanguageStats() {
        List<String> extraction = new LinkedList<>();
        for (Article a : SharedData.validArticles) {
            if (a.language != null) extraction.add(a.language);
        }
        ResultInfo info = Utils.getTopEntity(extraction);
        return info.key + " " + info.count;
    }

    private static String getCategoryStats() {
        List<String> cats = Utils.collectAllCategories();
        ResultInfo info = Utils.getTopEntity(cats);
        return info.key + " " + info.count;
    }

    private static String getRecentArticleStats() {
        if (SharedData.validArticles.isEmpty()) return "- -";
        return SharedData.validArticles.get(0).getFormattedDateAndUrl();
    }

    private static String getKeywordStats(List<ResultInfo> stats) {
        if (stats == null || stats.isEmpty()) return "- 0";
        ResultInfo top = stats.get(0);
        return top.key + " " + top.count;
    }

    // Writes sorted data to separate files based on the key.
    private static void writeGroupedData(List<ResultInfo> pairs) throws IOException {
        if (pairs.isEmpty()) return;

        Iterator<ResultInfo> it = pairs.iterator();
        ResultInfo first = it.next();
        String currentKey = first.key;
        List<String> currentBuffer = new LinkedList<>();
        currentBuffer.add(first.value);

        while (it.hasNext()) {
            ResultInfo p = it.next();
            if (!p.key.equals(currentKey)) {
                Utils.writeListToFile(currentKey + ".txt", currentBuffer);
                currentKey = p.key;
                currentBuffer.clear();
                currentBuffer.add(p.value);
            } else {
                String lastVal = ((LinkedList<String>)currentBuffer).getLast();
                if (!p.value.equals(lastVal)) currentBuffer.add(p.value);
            }
        }
        Utils.writeListToFile(currentKey + ".txt", currentBuffer);
    }

    private static void writeAllArticles() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("all_articles.txt"))) {
            for (Article a : SharedData.validArticles) {
                if(a.uuid != null && a.published != null) {
                    bw.write(a.uuid + " " + a.published);
                    bw.newLine();
                }
            }
        }
    }
}