package anipulse.view;

import anipulse.model.Anime;
import anipulse.model.Status;
import anipulse.model.ActionType;
import anipulse.model.UndoAction;
import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;
import anipulse.service.SearchService;
import anipulse.service.SortService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Stack;

public class AnimeListView extends JFrame {
    private final HomeView home;
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;
    private final boolean isAdmin;

    private final JTable table;
    private final DefaultTableModel model;

    private final JTextField titleSearch = new JTextField();
    private final JTextField studioSearch = new JTextField();
    private final JTextField genreSearch = new JTextField();
    private final JTextField yearSearch = new JTextField();

    private final Stack<UndoAction> undoStack = new Stack<>();

    public AnimeListView(HomeView home, AnimeRepository animeRepo, WatchLogRepository logRepo, boolean isAdmin) {
        this.home = home;
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;
        this.isAdmin = isAdmin;

        setTitle("AniPulse - Anime List");
        setSize(980, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        model = new DefaultTableModel(new Object[]{"ID","Title","Year","Studio","Genres","Status","Progress","Rating"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);

        initUI();
        refreshTable(animeRepo.getAll());
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Search Panel
        JPanel search = new JPanel(new GridLayout(2, 5, 8, 8));
        search.setBorder(BorderFactory.createTitledBorder("Search (Linear Search - partial match)"));

        search.add(new JLabel("Title contains:"));
        search.add(new JLabel("Studio contains:"));
        search.add(new JLabel("Genre contains:"));
        search.add(new JLabel("Year (exact):"));
        search.add(new JLabel(""));

        search.add(titleSearch);
        search.add(studioSearch);
        search.add(genreSearch);
        search.add(yearSearch);

        JButton searchBtn = new JButton("Search");
        search.add(searchBtn);

        searchBtn.addActionListener(e -> {
            try {
                List<Anime> result = SearchService.linearSearch(
                        animeRepo.getAll(),
                        titleSearch.getText(),
                        studioSearch.getText(),
                        genreSearch.getText(),
                        yearSearch.getText()
                );
                refreshTable(result);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        root.add(search, BorderLayout.NORTH);

        // Table
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit/Update");
        JButton delBtn = new JButton("Delete");
        JButton undoBtn = new JButton("Undo (Stack)");
        JButton sortAscBtn = new JButton("Sort Year Asc (MergeSort)");
        JButton sortDescBtn = new JButton("Sort Year Desc (MergeSort)");
        JButton binSearchBtn = new JButton("Binary Search (Exact Title)");
        JButton backBtn = new JButton("Back Home");

        btns.add(addBtn);
        btns.add(editBtn);
        btns.add(delBtn);
        btns.add(undoBtn);
        btns.add(sortAscBtn);
        btns.add(sortDescBtn);
        btns.add(binSearchBtn);
        btns.add(backBtn);

        addBtn.addActionListener(e -> openForm(null));
        editBtn.addActionListener(e -> {
            Anime selected = getSelectedAnime();
            if (selected == null) return;
            openForm(selected);
        });

        delBtn.addActionListener(e -> {
            Anime selected = getSelectedAnime();
            if (selected == null) return;

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete: " + selected.getTitle() + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            // push undo action
            undoStack.push(new UndoAction(ActionType.DELETE, cloneAnime(selected), null));

            animeRepo.getAll().remove(selected);
            trySave();

            logRepo.addLog("Deleted anime: " + selected.getTitle());
            refreshTable(animeRepo.getAll());
            home.refreshStatsAndRecent();
        });

        undoBtn.addActionListener(e -> undoLast());

        sortAscBtn.addActionListener(e -> {
            SortService.mergeSortByYear(animeRepo.getAll(), true);
            refreshTable(animeRepo.getAll());
            trySave();
        });

        sortDescBtn.addActionListener(e -> {
            SortService.mergeSortByYear(animeRepo.getAll(), false);
            refreshTable(animeRepo.getAll());
            trySave();
        });

        binSearchBtn.addActionListener(e -> binarySearchDialog());

        backBtn.addActionListener(e -> {
            home.refreshStatsAndRecent();
            home.setVisible(true);
            dispose();
        });

        // Permission: non-admin can still CRUD (personal tracker). If you want restrict delete:
        // delBtn.setEnabled(isAdmin);

        root.add(btns, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void binarySearchDialog() {
        String exact = JOptionPane.showInputDialog(this, "Enter exact title for Binary Search:");
        if (exact == null || exact.trim().isEmpty()) return;

        // create a copy list so sorting doesn't change current view order
        List<Anime> copy = new java.util.ArrayList<>(animeRepo.getAll());
        SearchService.sortByTitle(copy);

        int idx = SearchService.binarySearchExactTitle(copy, exact);
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "No exact match found.", "Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Anime found = copy.get(idx);
        JOptionPane.showMessageDialog(this,
                "Found:\n" + found.getTitle() + " (" + found.getReleaseYear() + ")\nStatus: " + found.getStatus()
                        + "\nProgress: " + found.progressText() + "\nRating: " + found.getRating(),
                "Binary Search Result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void undoLast() {
        if (undoStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nothing to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        UndoAction action = undoStack.pop();
        switch (action.getType()) {
            case ADD -> {
                // remove the "after"
                Anime after = action.getAfter();
                Anime real = animeRepo.findById(after.getId());
                if (real != null) animeRepo.getAll().remove(real);
                logRepo.addLog("Undo ADD: removed " + after.getTitle());
            }
            case DELETE -> {
                // re-add the "before"
                animeRepo.getAll().add(action.getBefore());
                logRepo.addLog("Undo DELETE: restored " + action.getBefore().getTitle());
            }
            case UPDATE -> {
                // restore "before"
                Anime before = action.getBefore();
                Anime current = animeRepo.findById(before.getId());
                if (current != null) {
                    replaceAnime(current, before);
                }
                logRepo.addLog("Undo UPDATE: restored " + before.getTitle());
            }
        }

        trySave();
        refreshTable(animeRepo.getAll());
        home.refreshStatsAndRecent();
    }

    private void openForm(Anime animeOrNull) {
        AnimeFormView fv = new AnimeFormView(this, animeRepo, logRepo, animeOrNull, undoStack);
        fv.setVisible(true);
        setVisible(false);
    }

    public void refreshTable(List<Anime> list) {
        model.setRowCount(0);
        for (Anime a : list) {
            model.addRow(new Object[]{
                    a.getId(),
                    a.getTitle(),
                    a.getReleaseYear(),
                    a.getStudio(),
                    a.getGenres(),
                    a.getStatus().name(),
                    a.progressText(),
                    a.getRating()
            });
        }
    }

    private Anime getSelectedAnime() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int id = (int) model.getValueAt(row, 0);
        Anime a = animeRepo.findById(id);
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Selected anime not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return a;
    }

    private void trySave() {
        try {
            animeRepo.save();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save data (IOException). Please check file permissions.\n" + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Anime cloneAnime(Anime a) {
        // manual clone to store in undo stack
        Anime c = new Anime();
        c.setId(a.getId());
        c.setTitle(a.getTitle());
        c.setStudio(a.getStudio());
        c.setGenres(a.getGenres());
        c.setReleaseYear(a.getReleaseYear());
        c.setTotalEpisodes(a.getTotalEpisodes());
        c.setWatchedEpisodes(a.getWatchedEpisodes());
        c.setStatus(a.getStatus());
        c.setRating(a.getRating());
        c.setNotes(a.getNotes());
        c.setDateAdded(a.getDateAdded());
        return c;
    }

    private void replaceAnime(Anime target, Anime source) {
        target.setTitle(source.getTitle());
        target.setStudio(source.getStudio());
        target.setGenres(source.getGenres());
        target.setReleaseYear(source.getReleaseYear());
        target.setTotalEpisodes(source.getTotalEpisodes());
        target.setWatchedEpisodes(source.getWatchedEpisodes());
        target.setStatus(source.getStatus());
        target.setRating(source.getRating());
        target.setNotes(source.getNotes());
        target.setDateAdded(source.getDateAdded());
    }
}
