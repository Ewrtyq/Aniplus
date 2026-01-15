package anipulse;

import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;
import anipulse.controller.AppController;

import javax.swing.SwingUtilities;
import java.nio.file.Paths;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Data files (relative to project working directory)
            String animePath = Paths.get("data", "anime.csv").toString();
            String logPath = Paths.get("data", "watchlog.csv").toString();

            AnimeRepository animeRepo = new AnimeRepository(animePath);
            WatchLogRepository logRepo = new WatchLogRepository(logPath);

            AppController controller = new AppController(animeRepo, logRepo);
            controller.start();
        });
    }
}
