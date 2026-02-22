import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Utils {

    // Loads lines from a file into a LinkedList.
    public static LinkedList<String> loadLinkedList(String path, boolean lower) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(path));
        LinkedList<String> result = new LinkedList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                String val = lower ? line.toLowerCase(Locale.ROOT) : line;
                if (!result.contains(val)) {
                    result.add(val);
                }
            }
        }
        return result;
    }

    public static HashSet<String> loadHashSet(String path, boolean lower) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(path));
        HashSet<String> result = new HashSet<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                String val = lower ? line.toLowerCase(Locale.ROOT) : line;
                result.add(val);// HashSet handles uniqueness efficiently
            }
        }
        return result;
    }

    // Wrapper to load categories specifically.
    public static LinkedList<String> loadCategories(String path) throws IOException {
        return loadLinkedList(path, false);
    }

    // Formats category names for file output (removes commas, replaces spaces with underscores).
    public static String normalizeCategoryName(String cat) {
        return cat.replace(",", "").trim().replaceAll("\\s+", "_");
    }

    // Handles absolute vs relative file paths to ensure correct file loading.
    public static String resolvePath(File baseDir, String relativePath) {
        File f = new File(relativePath);
        if (f.isAbsolute()) return relativePath;
        return new File(baseDir, relativePath).getAbsolutePath();
    }

    // Writes a list of strings to a specified output file.
    public static void writeListToFile(String filename, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Aggregates all valid and normalized categories from the processed articles.
    public static List<String> collectAllCategories() {
        List<String> cats = new LinkedList<>();
        for (Article a : SharedData.validArticles) {
            if (a.categories != null) {
                List<String> distinct = new LinkedList<>();
                for (String c : a.categories) {
                    if (SharedData.targetCategories.contains(c)) {
                        String norm = normalizeCategoryName(c);
                        if (!distinct.contains(norm)) distinct.add(norm);
                    }
                }
                cats.addAll(distinct);
            }
        }
        return cats;
    }

    // Finds the most frequent item in a list
    // Uses sorting and iteration to count frequencies
    // Ties are broken lexicographically (alphabetical order)
    public static ResultInfo getTopEntity(List<String> items) {
        if (items.isEmpty()) return new ResultInfo("-", 0);

        Collections.sort(items);

        String bestKey = "-";
        int maxCount = 0;

        Iterator<String> it = items.iterator();
        String curr = it.next();
        int currCount = 1;

        while (it.hasNext()) {
            String next = it.next();
            if (next.equals(curr)) {
                currCount++;
            } else {
                if (currCount > maxCount) {
                    maxCount = currCount;
                    bestKey = curr;
                } else if (currCount == maxCount && curr.compareTo(bestKey) < 0) {
                    bestKey = curr;
                }
                curr = next;
                currCount = 1;
            }
        }
        if (currCount > maxCount) {
            maxCount = currCount;
            bestKey = curr;
        } else if (currCount == maxCount && curr.compareTo(bestKey) < 0) {
            bestKey = curr;
        }

        return new ResultInfo(bestKey, maxCount);
    }
}