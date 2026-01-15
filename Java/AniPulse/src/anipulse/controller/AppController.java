package anipulse.controller;

import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;
import anipulse.view.LoginView;

public class AppController {
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;

    public AppController(AnimeRepository animeRepo, WatchLogRepository logRepo) {
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;
    }

    public void start() {
        LoginView lv = new LoginView(this, animeRepo, logRepo);
        lv.setVisible(true);
    }
}
