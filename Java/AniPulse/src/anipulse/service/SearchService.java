package anipulse.service;

import anipulse.model.Anime;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchService {

    // Linear partial match (title/studio/genre), and optional year exact
    public static List<Anime> linearSearch(List<Anime> list, String titlePart, String studioPart, String genrePart, String yearText) {
        List<Anime> out = new ArrayList<>();
        Integer year = null;

        if (yearText != null && !yearText.trim().isEmpty()) {
            try {
                year = Integer.parseInt(yearText.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Year must be a number.");
            }
        }

        for (Anime a : list) {
            boolean ok = true;

            if (titlePart != null && !titlePart.trim().isEmpty()) {
                String p = titlePart.trim().toLowerCase();
                ok &= a.getTitle() != null && a.getTitle().toLowerCase().contains(p);
            }
            if (studioPart != null && !studioPart.trim().isEmpty()) {
                String p = studioPart.trim().toLowerCase();
                ok &= a.getStudio() != null && a.getStudio().toLowerCase().contains(p);
            }
            if (genrePart != null && !genrePart.trim().isEmpty()) {
                String p = genrePart.trim().toLowerCase();
                ok &= a.getGenres() != null && a.getGenres().toLowerCase().contains(p);
            }
            if (year != null) {
                ok &= a.getReleaseYear() == year;
            }

            if (ok) out.add(a);
        }
        return out;
    }

    // Binary search exact title (requires list sorted by title)
    public static int binarySearchExactTitle(List<Anime> sortedByTitle, String exactTitle) {
        if (exactTitle == null) return -1;
        String key = exactTitle.trim().toLowerCase();

        int lo = 0, hi = sortedByTitle.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            String midTitle = sortedByTitle.get(mid).getTitle().trim().toLowerCase();
            int cmp = midTitle.compareTo(key);
            if (cmp == 0) return mid;
            if (cmp < 0) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    public static void sortByTitle(List<Anime> list) {
        list.sort(Comparator.comparing(a -> a.getTitle().toLowerCase()));
    }
}
