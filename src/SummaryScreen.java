import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SummaryScreen {
    public static void show(JFrame parentFrame, List<Question> questions, List<Integer> userAnswers, int score, String leaderboardFile) {
        JFrame summaryFrame = new JFrame("Quiz Summary");
        summaryFrame.setSize(800, 600);
        summaryFrame.setLayout(new BorderLayout(10, 10));
        summaryFrame.getContentPane().setBackground(new Color(50, 50, 80));

        JLabel resultLabel = new JLabel("Your Score: " + score + " / " + questions.size(), JLabel.CENTER);
        resultLabel.setFont(new Font("Serif", Font.BOLD, 26));
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        summaryFrame.add(resultLabel, BorderLayout.NORTH);

        JPanel reviewPanel = new JPanel();
        reviewPanel.setLayout(new BoxLayout(reviewPanel, BoxLayout.Y_AXIS));
        reviewPanel.setBackground(new Color(60, 60, 90));

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int userAnswer = userAnswers.get(i);

            JPanel questionPanel = new JPanel();
            questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
            questionPanel.setBackground(userAnswer == q.correctIndex ? new Color(200, 255, 200) : new Color(255, 200, 200));
            questionPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            JLabel questionLabel = new JLabel("Q" + (i + 1) + ": " + q.question);
            questionLabel.setFont(new Font("Serif", Font.BOLD, 18));
            questionPanel.add(questionLabel);
            questionPanel.add(Box.createVerticalStrut(8));

            for (int j = 0; j < q.options.length; j++) {
                String optionText = q.options[j];
                JLabel optionLabel = new JLabel("• " + optionText);
                optionLabel.setFont(new Font("Serif", Font.BOLD, 16));

                if (j == q.correctIndex) {
                    optionLabel.setText("• " + optionText + " ✅");
                    optionLabel.setForeground(new Color(0, 128, 0));
                } else if (j == userAnswer) {
                    optionLabel.setText("• " + optionText + " ❌");
                    optionLabel.setForeground(Color.RED);
                } else {
                    optionLabel.setForeground(Color.WHITE);
                }

                questionPanel.add(optionLabel);
            }

            reviewPanel.add(questionPanel);
            reviewPanel.add(Box.createVerticalStrut(12));
        }

        JScrollPane scrollPane = new JScrollPane(reviewPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        summaryFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(50, 50, 80));

        JButton restartButton = new JButton("Restart Quiz");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        restartButton.addActionListener(e -> {
            summaryFrame.dispose();
            parentFrame.dispose();
            new QuizApp();
        });
        bottomPanel.add(restartButton);

        JButton leaderboardButton = new JButton("View Leaderboard");
        leaderboardButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        leaderboardButton.addActionListener(e -> Leaderboard.show(leaderboardFile));
        bottomPanel.add(leaderboardButton);

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeButton.addActionListener(e -> summaryFrame.dispose());
        bottomPanel.add(closeButton);

        summaryFrame.add(bottomPanel, BorderLayout.SOUTH);
        summaryFrame.setLocationRelativeTo(null);
        summaryFrame.setVisible(true);
    }
}