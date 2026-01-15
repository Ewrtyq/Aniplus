package anipulse.model;

import java.time.LocalDate;

public class Anime {
    private int id;
    private String title;
    private String studio;
    private String genres; // comma-separated
    private int releaseYear;
    private int totalEpisodes;
    private int watchedEpisodes;
    private Status status;
    private double rating; // 0-10
    private String notes;
    private LocalDate dateAdded;

    public Anime() {}

    public Anime(int id, String title, String studio, String genres, int releaseYear,
                 int totalEpisodes, int watchedEpisodes, Status status, double rating,
                 String notes, LocalDate dateAdded) {
        this.id = id;
        this.title = title;
        this.studio = studio;
        this.genres = genres;
        this.releaseYear = releaseYear;
        this.totalEpisodes = totalEpisodes;
        this.watchedEpisodes = watchedEpisodes;
        this.status = status;
        this.rating = rating;
        this.notes = notes;
        this.dateAdded = dateAdded;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getStudio() { return studio; }
    public void setStudio(String studio) { this.studio = studio; }

    public String getGenres() { return genres; }
    public void setGenres(String genres) { this.genres = genres; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public int getTotalEpisodes() { return totalEpisodes; }
    public void setTotalEpisodes(int totalEpisodes) { this.totalEpisodes = totalEpisodes; }

    public int getWatchedEpisodes() { return watchedEpisodes; }
    public void setWatchedEpisodes(int watchedEpisodes) { this.watchedEpisodes = watchedEpisodes; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDate getDateAdded() { return dateAdded; }
    public void setDateAdded(LocalDate dateAdded) { this.dateAdded = dateAdded; }

    public String progressText() {
        return watchedEpisodes + "/" + totalEpisodes;
    }
}
