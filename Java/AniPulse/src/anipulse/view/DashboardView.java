package anipulse.view;

import anipulse.model.Anime;
import anipulse.model.WatchLog;
import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class DashboardView extends JFrame {
    private final HomeView home;
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;

    private JLabel totalLbl = new JLabel();
    private JLabel watchingLbl = new JLabel();
    private JLabel completedLbl = new JLabel();
    private JLabel avgRatingLbl = new JLabel();
    private JLabel topGenresLbl = new JLabel();

    private DefaultListModel<String> activityModel = new DefaultListModel<>();

    public DashboardView(HomeView home, AnimeRepository animeRepo, WatchLogRepository logRepo) {
        this.home = home;
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;

        setTitle("AniPulse - Admin Dashboard");
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        refreshDashboard();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel stats = new JPanel(new GridLayout(2, 3, 10, 10));
        stats.add(card("Total Anime", totalLbl));
        stats.add(card("Watching", watchingLbl));
        stats.add(card("Completed", completedLbl));
        stats.add(card("Average Rating", avgRatingLbl));
        stats.add(card("Top Genres", topGenresLbl));

        JButton refreshBtn = new JButton("Refresh (Real-time)");
        refreshBtn.addActionListener(e -> refreshDashboard());
        JPanel refreshCard = new JPanel(new BorderLayout());
        refreshCard.setBorder(BorderFactory.createTitledBorder("Actions"));
        refreshCard.add(refreshBtn, BorderLayout.CENTER);
        stats.add(refreshCard);

        root.add(stats, BorderLayout.NORTH);

        JPanel activity = new JPanel(new BorderLayout());
        activity.setBorder(BorderFactory.createTitledBorder("Recent Activity Feed (LinkedList)"));
        JList<String> list = new JList<>(activityModel);
        activity.add(new JScrollPane(list), BorderLayout.CENTER);

        root.add(activity, BorderLayout.CENTER);

        JButton back = new JButton("Back Home");
        back.addActionListener(e -> {
            home.refreshStatsAndRecent();
            home.setVisible(true);
            dispose();
        });
        root.add(back, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        value.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void refreshDashboard() {
        List<Anime> all = animeRepo.getAll();
        int total = all.size();
        int watching = 0;
        int completed = 0;
        double sum = 0;
        int rated = 0;

        Map<String, Integer> genreCount = new HashMap<>();

        for (Anime a : all) {
            switch (a.getStatus()) {
                case WATCHING -> watching++;
                case COMPLETED -> completed++;
            }
            if (a.getRating() > 0) { sum += a.getRating(); rated++; }

            String g = a.getGenres() == null ? "" : a.getGenres();
            for (String part : g.split(",")) {
                String key = part.trim();
                if (key.isEmpty()) continue;
                genreCount.put(key, genreCount.getOrDefault(key, 0) + 1);
            }
        }

        totalLbl.setText(String.valueOf(total));
        watchingLbl.setText(String.valueOf(watching));
        completedLbl.setText(String.valueOf(completed));
        avgRatingLbl.setText(rated == 0 ? "0.0" : String.format("%.2f", sum / rated));

        // Top 3 genres
        List<Map.Entry<String,Integer>> entries = new ArrayList<>(genreCount.entrySet());
        entries.sort((a,b) -> b.getValue() - a.getValue());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, entries.size()); i++) {
            if (i > 0) sb.append(" | ");
            sb.append(entries.get(i).getKey()).append(": ").append(entries.get(i).getValue());
        }
        topGenresLbl.setText(sb.length() == 0 ? "N/A" : sb.toString());

        // Activity feed
        activityModel.clear();
        List<WatchLog> logs = logRepo.getLogs();
        int start = Math.max(0, logs.size() - 10);
        for (int i = logs.size() - 1; i >= start; i--) {
            WatchLog wl = logs.get(i);
            activityModel.addElement(wl.getTimestamp().toString() + " - " + wl.getMessage());
        }
    }
}
