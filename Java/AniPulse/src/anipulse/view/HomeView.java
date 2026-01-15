package anipulse.view;

import anipulse.model.Anime;
import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class HomeView extends JFrame {
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;
    private final boolean isAdmin;
    private final String username;

    private final Deque<Anime> recentQueue = new ArrayDeque<>(); // Queue (carousel)
    private final DefaultListModel<String> recentModel = new DefaultListModel<>();

    private JLabel totalLbl, watchingLbl, completedLbl, avgRatingLbl;

    public HomeView(AnimeRepository animeRepo, WatchLogRepository logRepo, boolean isAdmin, String username) {
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;
        this.isAdmin = isAdmin;
        this.username = username;

        setTitle("AniPulse - Home");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        refreshStatsAndRecent();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top welcome + recent
        JPanel top = new JPanel(new BorderLayout(10, 10));
        JLabel welcome = new JLabel("Welcome, " + username + "!");
        welcome.setFont(new Font("Arial", Font.BOLD, 18));
        top.add(welcome, BorderLayout.WEST);

        JPanel recentPanel = new JPanel(new BorderLayout());
        recentPanel.setBorder(BorderFactory.createTitledBorder("Recently Added (Last 5)"));
        JList<String> recentList = new JList<>(recentModel);
        recentPanel.add(new JScrollPane(recentList), BorderLayout.CENTER);
        top.add(recentPanel, BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);

        // Center stats
        JPanel stats = new JPanel(new GridLayout(2, 2, 10, 10));
        stats.setBorder(BorderFactory.createTitledBorder("Summary Statistics"));

        totalLbl = new JLabel();
        watchingLbl = new JLabel();
        completedLbl = new JLabel();
        avgRatingLbl = new JLabel();

        stats.add(wrapStat("Total Anime", totalLbl));
        stats.add(wrapStat("Watching", watchingLbl));
        stats.add(wrapStat("Completed", completedLbl));
        stats.add(wrapStat("Average Rating", avgRatingLbl));

        root.add(stats, BorderLayout.CENTER);

        // Bottom buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton listBtn = new JButton("Open Anime List");
        JButton dashBtn = new JButton("Admin Dashboard");
        JButton exitBtn = new JButton("Exit");

        btns.add(listBtn);
        if (isAdmin) btns.add(dashBtn);
        btns.add(exitBtn);

        listBtn.addActionListener(e -> {
            AnimeListView av = new AnimeListView(this, animeRepo, logRepo, isAdmin);
            av.setVisible(true);
            setVisible(false);
        });

        dashBtn.addActionListener(e -> {
            DashboardView dv = new DashboardView(this, animeRepo, logRepo);
            dv.setVisible(true);
            setVisible(false);
        });

        exitBtn.addActionListener(e -> System.exit(0));

        root.add(btns, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel wrapStat(String title, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    public void refreshStatsAndRecent() {
        List<Anime> all = animeRepo.getAll();

        int total = all.size();
        int watching = 0;
        int completed = 0;
        double sum = 0;
        int ratedCount = 0;

        // rebuild recent queue based on dateAdded-ish (simpler: last 5 in list order)
        recentQueue.clear();
        recentModel.clear();

        int start = Math.max(0, all.size() - 5);
        for (int i = start; i < all.size(); i++) {
            Anime a = all.get(i);
            recentQueue.addLast(a);
        }
        for (Anime a : recentQueue) {
            recentModel.addElement(a.getTitle() + " (" + a.getReleaseYear() + ")");
        }

        for (Anime a : all) {
            switch (a.getStatus()) {
                case WATCHING -> watching++;
                case COMPLETED -> completed++;
            }
            if (a.getRating() > 0) {
                sum += a.getRating();
                ratedCount++;
            }
        }

        totalLbl.setText(String.valueOf(total));
        watchingLbl.setText(String.valueOf(watching));
        completedLbl.setText(String.valueOf(completed));
        avgRatingLbl.setText(ratedCount == 0 ? "0.0" : String.format("%.2f", sum / ratedCount));
    }
}
