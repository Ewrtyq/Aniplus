package anipulse.view;

import anipulse.model.Anime;
import anipulse.model.Status;
import anipulse.model.ActionType;
import anipulse.model.UndoAction;
import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;
import anipulse.service.ValidationService;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Stack;

public class AnimeFormView extends JFrame {
    private final AnimeListView listView;
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;
    private final Anime editing; // null means adding
    private final Stack<UndoAction> undoStack;

    private JTextField titleField = new JTextField();
    private JTextField studioField = new JTextField();
    private JTextField genresField = new JTextField();
    private JTextField yearField = new JTextField();
    private JTextField totalEpField = new JTextField();
    private JTextField watchedEpField = new JTextField();
    private JComboBox<Status> statusBox = new JComboBox<>(Status.values());
    private JTextField ratingField = new JTextField();
    private JTextArea notesArea = new JTextArea(4, 20);

    public AnimeFormView(AnimeListView listView, AnimeRepository animeRepo, WatchLogRepository logRepo,
                         Anime editing, Stack<UndoAction> undoStack) {
        this.listView = listView;
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;
        this.editing = editing;
        this.undoStack = undoStack;

        setTitle(editing == null ? "Add Anime" : "Edit Anime");
        setSize(560, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        if (editing != null) fillForm(editing);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        addRow(form, c, r++, "Title*", titleField);
        addRow(form, c, r++, "Studio", studioField);
        addRow(form, c, r++, "Genres (comma)", genresField);
        addRow(form, c, r++, "Release Year*", yearField);
        addRow(form, c, r++, "Total Episodes*", totalEpField);
        addRow(form, c, r++, "Watched Episodes*", watchedEpField);
        addRow(form, c, r++, "Status*", statusBox);
        addRow(form, c, r++, "Rating (0-10)*", ratingField);

        c.gridx = 0; c.gridy = r; c.weightx = 0;
        form.add(new JLabel("Notes"), c);
        c.gridx = 1; c.gridy = r; c.weightx = 1.0;
        JScrollPane sp = new JScrollPane(notesArea);
        form.add(sp, c);

        root.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        btns.add(saveBtn);
        btns.add(cancelBtn);

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> {
            listView.setVisible(true);
            dispose();
        });

        root.add(btns, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1; c.gridy = row; c.weightx = 1.0;
        form.add(field, c);
    }

    private void fillForm(Anime a) {
        titleField.setText(a.getTitle());
        studioField.setText(a.getStudio());
        genresField.setText(a.getGenres());
        yearField.setText(String.valueOf(a.getReleaseYear()));
        totalEpField.setText(String.valueOf(a.getTotalEpisodes()));
        watchedEpField.setText(String.valueOf(a.getWatchedEpisodes()));
        statusBox.setSelectedItem(a.getStatus());
        ratingField.setText(String.valueOf(a.getRating()));
        notesArea.setText(a.getNotes());
    }

    private void onSave() {
        try {
            Anime a = new Anime();
            if (editing == null) {
                a.setId(animeRepo.nextId());
                a.setDateAdded(LocalDate.now());
            } else {
                a.setId(editing.getId());
                a.setDateAdded(editing.getDateAdded());
            }

            a.setTitle(titleField.getText().trim());
            a.setStudio(studioField.getText().trim());
            a.setGenres(genresField.getText().trim());

            // Handle number conversions with NumberFormatException
            int year = Integer.parseInt(yearField.getText().trim());
            int totalEp = Integer.parseInt(totalEpField.getText().trim());
            int watchedEp = Integer.parseInt(watchedEpField.getText().trim());
            double rating = Double.parseDouble(ratingField.getText().trim());

            a.setReleaseYear(year);
            a.setTotalEpisodes(totalEp);
            a.setWatchedEpisodes(watchedEp);
            a.setStatus((Status) statusBox.getSelectedItem());
            a.setRating(rating);
            a.setNotes(notesArea.getText());

            // Validation (duplicate title, ranges, negatives, etc.)
            Integer ignoreId = (editing == null) ? null : editing.getId();
            ValidationService.validateAnime(a, animeRepo.getAll(), ignoreId);

            if (editing == null) {
                animeRepo.getAll().add(a);
                undoStack.push(new UndoAction(ActionType.ADD, null, cloneAnime(a)));
                logRepo.addLog("Added anime: " + a.getTitle() + " (" + a.getReleaseYear() + ")");
            } else {
                // push undo before update
                undoStack.push(new UndoAction(ActionType.UPDATE, cloneAnime(editing), cloneAnime(a)));
                applyUpdate(editing, a);
                logRepo.addLog("Updated anime: " + a.getTitle() + " | Status=" + a.getStatus() + " | Progress=" + a.progressText());
            }

            try {
                animeRepo.save();
            } catch (IOException ioe) {
                JOptionPane.showMessageDialog(this,
                        "Failed to save data (IOException).\n" + ioe.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }

            listView.refreshTable(animeRepo.getAll());
            listView.setVisible(true);
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid number format.\nYear, Episodes, and Rating must be valid numbers.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyUpdate(Anime target, Anime source) {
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

    private Anime cloneAnime(Anime a) {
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
}
