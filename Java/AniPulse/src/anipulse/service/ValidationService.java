package anipulse.service;

import anipulse.model.Anime;

import java.time.Year;
import java.util.List;

public class ValidationService {
    public static void validateAnime(Anime a, List<Anime> existing, Integer ignoreId) {
        if (a.getTitle() == null || a.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        String t = a.getTitle().trim().toLowerCase();
        for (Anime e : existing) {
            if (ignoreId != null && e.getId() == ignoreId) continue;
            if (e.getTitle() != null && e.getTitle().trim().toLowerCase().equals(t)) {
                throw new IllegalArgumentException("Anime title already exists. Please enter a unique title.");
            }
        }

        int currentYear = Year.now().getValue();
        if (a.getReleaseYear() < 1960 || a.getReleaseYear() > currentYear) {
            throw new IllegalArgumentException("Year must be a number between 1960 and " + currentYear + ".");
        }

        if (a.getTotalEpisodes() <= 0) {
            throw new IllegalArgumentException("Total episodes must be a positive number.");
        }

        if (a.getWatchedEpisodes() < 0) {
            throw new IllegalArgumentException("Watched episodes cannot be negative.");
        }

        if (a.getWatchedEpisodes() > a.getTotalEpisodes()) {
            throw new IllegalArgumentException("Episodes watched cannot exceed total episodes.");
        }

        if (a.getRating() < 0 || a.getRating() > 10) {
            throw new IllegalArgumentException("Rating must be between 0 and 10.");
        }
    }
}
