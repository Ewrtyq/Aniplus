package anipulse.view;

import anipulse.controller.AppController;
import anipulse.repo.AnimeRepository;
import anipulse.repo.WatchLogRepository;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    private final AppController appController;
    private final AnimeRepository animeRepo;
    private final WatchLogRepository logRepo;

    public LoginView(AppController appController, AnimeRepository animeRepo, WatchLogRepository logRepo) {
        this.appController = appController;
        this.animeRepo = animeRepo;
        this.logRepo = logRepo;

        setTitle("AniPulse - Login");
        setSize(420, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("AniPulse");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        panel.add(title, c);

        c.gridwidth = 1;

        JLabel roleLbl = new JLabel("Role:");
        c.gridx = 0; c.gridy = 1;
        panel.add(roleLbl, c);

        JComboBox<String> roleBox = new JComboBox<>(new String[]{"User", "Admin"});
        c.gridx = 1; c.gridy = 1;
        panel.add(roleBox, c);

        JLabel userLbl = new JLabel("Username:");
        c.gridx = 0; c.gridy = 2;
        panel.add(userLbl, c);

        JTextField userField = new JTextField();
        c.gridx = 1; c.gridy = 2;
        panel.add(userField, c);

        JLabel passLbl = new JLabel("Password:");
        c.gridx = 0; c.gridy = 3;
        panel.add(passLbl, c);

        JPasswordField passField = new JPasswordField();
        c.gridx = 1; c.gridy = 3;
        panel.add(passField, c);

        JButton loginBtn = new JButton("Login");
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        panel.add(loginBtn, c);

        JLabel hint = new JLabel("Admin login: admin / admin123");
        hint.setFont(new Font("Arial", Font.PLAIN, 12));
        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        panel.add(hint, c);

        loginBtn.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());

            // Simple auth 
            if ("Admin".equals(role)) {
                if (!user.equals("admin") || !pass.equals("admin123")) {
                    JOptionPane.showMessageDialog(this, "Invalid admin credentials.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                if (user.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Username cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Open Home
            HomeView hv = new HomeView(animeRepo, logRepo, "Admin".equals(role), user.isEmpty() ? role : user);
            hv.setVisible(true);
            dispose();
        });

        setContentPane(panel);
    }
}
