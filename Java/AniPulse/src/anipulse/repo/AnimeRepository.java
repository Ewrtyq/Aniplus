package anipulse.repo;

import anipulse.model.Anime;
import anipulse.model.Status;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AnimeRepository {
    private final String filePath;
    private final ArrayList<Anime> items = new ArrayList<>();

    public AnimeRepository(String filePath) {
        this.filePath = filePath;
        try {
            ensureFile();
            load();
        } catch (IOException e) {
            // If file can't load, start empty but don't crash UI
            e.printStackTrace();
        }
    }

    private void ensureFile() throws IOException {
        Path p = Path.of(filePath);
        if (p.getParent() != null && !Files.exists(p.getParent())) {
            Files.createDirectories(p.getParent());
        }
        if (!Files.exists(p)) {
            Files.createFile(p);
            // header
            try (BufferedWriter bw = Files.newBufferedWriter(p)) {
                bw.write("id,title,studio,genres,releaseYear,totalEpisodes,watchedEpisodes,status,rating,notes,dateAdded");
                bw.newLine();
            }
        }
    }

    public List<Anime> getAll() {
        return items;
    }

    public void load() throws IOException {
        items.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                if (line.trim().isEmpty()) continue;

                // Simple CSV (notes can break if contains commas). We'll escape notes by replacing commas with <c>.
                String[] parts = line.split(",", -1);
                if (parts.length < 11) continue;

                Anime a = new Anime();
                a.setId(Integer.parseInt(parts[0]));
                a.setTitle(unescape(parts[1]));
                a.setStudio(unescape(parts[2]));
                a.setGenres(unescape(parts[3]));
                a.setReleaseYear(Integer.parseInt(parts[4]));
                a.setTotalEpisodes(Integer.parseInt(parts[5]));
                a.setWatchedEpisodes(Integer.parseInt(parts[6]));
                a.setStatus(Status.valueOf(parts[7]));
                a.setRating(Double.parseDouble(parts[8]));
                a.setNotes(unescape(parts[9]));
                a.setDateAdded(LocalDate.parse(parts[10]));

                items.add(a);
            }
        }
    }

    public void save() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("id,title,studio,genres,releaseYear,totalEpisodes,watchedEpisodes,status,rating,notes,dateAdded");
            bw.newLine();
            for (Anime a : items) {
                bw.write(a.getId() + ","
                        + escape(a.getTitle()) + ","
                        + escape(a.getStudio()) + ","
                        + escape(a.getGenres()) + ","
                        + a.getReleaseYear() + ","
                        + a.getTotalEpisodes() + ","
                        + a.getWatchedEpisodes() + ","
                        + a.getStatus().name() + ","
                        + a.getRating() + ","
                        + escape(a.getNotes()) + ","
                        + a.getDateAdded().toString()
                );
                bw.newLine();
            }
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        // Replace commas so split works
        return s.replace(",", "<c>").replace("\n", "<n>");
    }

    private String unescape(String s) {
        if (s == null) return "";
        return s.replace("<c>", ",").replace("<n>", "\n");
    }

    public int nextId() {
        int max = 0;
        for (Anime a : items) max = Math.max(max, a.getId());
        return max + 1;
    }

    public Anime findById(int id) {
        for (Anime a : items) {
            if (a.getId() == id) return a;
        }
        return null;
    }
}
