import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class Leaderboard {

    public static void saveScore(String name, int score, int total, String filename) {
        if (name != null && !name.trim().isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
                writer.write(name + "," + score + "," + total);
                writer.newLine();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error saving to leaderboard.");
            }
        }
    }

    public static void show(String filename) {
        JFrame leaderboardFrame = new JFrame("🏆 Leaderboard");
        leaderboardFrame.setSize(700, 600);
        leaderboardFrame.setLayout(new BorderLayout());
        leaderboardFrame.getContentPane().setBackground(new Color(50, 50, 80));

        JLabel titleLabel = new JLabel("Top Performers", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        leaderboardFrame.add(titleLabel, BorderLayout.NORTH);

        JPanel scoresPanel = new JPanel();
        scoresPanel.setLayout(new BoxLayout(scoresPanel, BoxLayout.Y_AXIS));
        scoresPanel.setBackground(new Color(60, 60, 90));

        List<String[]> entries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    entries.add(parts);
                }
            }
        } catch (IOException e) {
            JLabel errorLabel = new JLabel("No leaderboard data available.");
            errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
            errorLabel.setForeground(Color.WHITE);
            scoresPanel.add(errorLabel);
        }

        entries.sort((a, b) -> Integer.parseInt(b[1]) - Integer.parseInt(a[1]));

        for (int i = 0; i < entries.size(); i++) {
            String name = entries.get(i)[0];
            int score = Integer.parseInt(entries.get(i)[1]);
            int total = Integer.parseInt(entries.get(i)[2]);
            double percentage = (double) score / total;

            String rankEmoji = switch (i) {
                case 0 -> "🥇";
                case 1 -> "🥈";
                case 2 -> "🥉";
                default -> "⭐";
            };

            Color bgColor = percentage >= 0.8 ? new Color(200, 255, 200) :
                    percentage >= 0.5 ? new Color(255, 250, 200) :
                            new Color(255, 200, 200);

            JPanel entryPanel = new JPanel(new BorderLayout());
            entryPanel.setBackground(bgColor);
            entryPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

            JLabel emojiLabel = new JLabel(rankEmoji);
            emojiLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
            entryPanel.add(emojiLabel, BorderLayout.WEST);

            JLabel nameLabel = new JLabel(name, JLabel.CENTER);
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
            entryPanel.add(nameLabel, BorderLayout.CENTER);

            JLabel scoreLabel = new JLabel(score + "/" + total, JLabel.RIGHT);
            scoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
            entryPanel.add(scoreLabel, BorderLayout.EAST);

            scoresPanel.add(entryPanel);
            scoresPanel.add(Box.createVerticalStrut(8));
        }

        JScrollPane scrollPane = new JScrollPane(scoresPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        leaderboardFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(50, 50, 80));

        JButton resetButton = new JButton("Reset Leaderboard");
        resetButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        resetButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(leaderboardFrame, "Are you sure you want to reset the leaderboard?", "Confirm Reset", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                    writer.print("");
                    JOptionPane.showMessageDialog(leaderboardFrame, "Leaderboard has been reset.");
                    leaderboardFrame.dispose();
                    show(filename);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(leaderboardFrame, "Error resetting leaderboard.");
                }
            }
        });
        bottomPanel.add(resetButton);

        leaderboardFrame.add(bottomPanel, BorderLayout.SOUTH);
        leaderboardFrame.setLocationRelativeTo(null);
        leaderboardFrame.setVisible(true);
    }
}