package anipulse.repo;

import anipulse.model.WatchLog;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

public class WatchLogRepository {
    private final String filePath;
    private final LinkedList<WatchLog> logs = new LinkedList<>();

    public WatchLogRepository(String filePath) {
        this.filePath = filePath;
        try {
            ensureFile();
            load();
        } catch (IOException e) {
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
            try (BufferedWriter bw = Files.newBufferedWriter(p)) {
                bw.write("timestamp,message");
                bw.newLine();
            }
        }
    }

    public List<WatchLog> getLogs() {
        return logs;
    }

    public void addLog(String message) {
        WatchLog wl = new WatchLog(LocalDateTime.now(), message);
        logs.add(wl);
        // keep last 50
        while (logs.size() > 50) logs.removeFirst();
        try {
            save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() throws IOException {
        logs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",", 2);
                if (parts.length < 2) continue;
                LocalDateTime t = LocalDateTime.parse(parts[0]);
                String msg = parts[1].replace("<c>", ",").replace("<n>", "\n");
                logs.add(new WatchLog(t, msg));
            }
        }
    }

    public void save() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("timestamp,message");
            bw.newLine();
            for (WatchLog wl : logs) {
                String msg = wl.getMessage().replace(",", "<c>").replace("\n", "<n>");
                bw.write(wl.getTimestamp().toString() + "," + msg);
                bw.newLine();
            }
        }
    }
}
