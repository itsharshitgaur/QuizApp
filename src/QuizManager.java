import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class QuizManager {
    private JFrame frame;
    private JLabel questionLabel;
    private JButton[] optionButtons = new JButton[4];
    private JButton submitButton;
    private List<Question> questions;
    private List<Integer> userAnswers = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private Timer countdownTimer;
    private int timeLeft = 10;
    private String questionFile;
    private String leaderboardFile;
    private String playerName;
    private static final int MAX_QUESTIONS = 10;
    private boolean blinkState = false;
    private int selectedOption = -1;
    private int progressAngle = 360;

    public QuizManager(String questionFile, String leaderboardFile) {
        this.questionFile = questionFile;
        this.leaderboardFile = leaderboardFile;
        this.questions = QuestionLoader.loadQuestions(questionFile);
    }

    public void startQuiz() {
        playerName = JOptionPane.showInputDialog("Enter your name:");
        if (playerName == null || playerName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Name is required to start the quiz.");
            return;
        }

        String difficulty = JOptionPane.showInputDialog("Choose difficulty: Easy / Medium / Hard / All");
        questions = QuestionLoader.filterQuestions(questions, difficulty);
        Collections.shuffle(questions);
        if (questions.size() > MAX_QUESTIONS) {
            questions = questions.subList(0, MAX_QUESTIONS);
        }

        frame = new JFrame("Quiz Game");
        frame.setSize(800, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(50, 50, 80));

        JPanel questionPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, Color.CYAN, getWidth(), getHeight(), Color.MAGENTA);
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(4));
                g2.drawRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 20, 20);
            }
        };
        questionPanel.setLayout(new BorderLayout());
        questionPanel.setPreferredSize(new Dimension(750, 160));
        questionPanel.setBackground(new Color(50, 50, 80));
        questionPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        questionLabel = new JLabel("Question", JLabel.CENTER);
        questionLabel.setFont(new Font("Serif", Font.BOLD, 25));
        questionLabel.setForeground(Color.WHITE);
        questionPanel.add(questionLabel, BorderLayout.CENTER);
        frame.add(questionPanel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 150, 20, 150));
        optionsPanel.setBackground(new Color(50, 50, 80));

        for (int i = 0; i < 4; i++) {
            final int index = i;
            optionButtons[i] = new JButton() {
                private boolean hovered = false;

                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    Color startColor = (index == selectedOption) ? Color.ORANGE : (hovered ? Color.CYAN : Color.MAGENTA);
                    Color endColor = (index == selectedOption) ? Color.RED : (hovered ? Color.MAGENTA : Color.CYAN);
                    GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                    g2.setPaint(gp);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 15, 15);

                    g2.setFont(getFont());
                    g2.setColor(Color.WHITE);
                    FontMetrics fm = g2.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(getText())) / 2;
                    int y = (getHeight() + fm.getAscent()) / 2 - 2;
                    g2.drawString(getText(), x, y);
                }

                {
                    setFont(new Font("SansSerif", Font.BOLD, 25));
                    setContentAreaFilled(false);
                    setBorderPainted(false);
                    setOpaque(false);
                    setPreferredSize(new Dimension(100, 40));
                    setForeground(Color.WHITE);

                    addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent e) {
                            hovered = true;
                            repaint();
                        }

                        public void mouseExited(MouseEvent e) {
                            hovered = false;
                            repaint();
                        }
                    });

                    addActionListener(e -> {
                        selectedOption = index;
                        submitButton.setEnabled(true);
                        repaint();
                        for (JButton btn : optionButtons) btn.repaint();
                    });
                }
            };
            optionsPanel.add(optionButtons[i]);
        }
        frame.add(optionsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        bottomPanel.setBackground(new Color(50, 50, 80));

        JPanel timerCircle = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(timeLeft <= 4 ? Color.RED : Color.GREEN);
                g2.setStroke(new BasicStroke(8));
                g2.drawArc(10, 10, 60, 60, 90, -progressAngle);

                String timeText = String.valueOf(timeLeft);
                g2.setFont(new Font("SansSerif", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(timeText);
                int textHeight = fm.getAscent();
                g2.setColor(blinkState && timeLeft <= 4 ? Color.RED : Color.WHITE);
                int x = (80 - textWidth) / 2;
                int y = (80 + textHeight) / 2 - 4;
                g2.drawString(timeText, x, y);
            }
        };
        timerCircle.setPreferredSize(new Dimension(80, 80));
        timerCircle.setOpaque(false);
        bottomPanel.add(timerCircle, BorderLayout.WEST);

        submitButton = new JButton("Submit") {
            private boolean hovered = false;

            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0,
                        hovered ? Color.ORANGE : Color.PINK,
                        getWidth(), getHeight(),
                        hovered ? Color.RED : Color.ORANGE);
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 20, 20);

                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), x, y);
            }

            {
                setFont(new Font("SansSerif", Font.BOLD, 16));
                setContentAreaFilled(false);
                setBorderPainted(false);
                setOpaque(false);
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(120, 50));
                setEnabled(false);

                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }
        };
        bottomPanel.add(submitButton, BorderLayout.EAST);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> checkAnswer());

        showQuestion();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void showQuestion() {
        if (currentIndex >= questions.size()) {
            Leaderboard.saveScore(playerName, score, questions.size(), leaderboardFile);
            SummaryScreen.show(frame, questions, userAnswers, score, leaderboardFile);
            return;
        }

        Question q = questions.get(currentIndex);
        questionLabel.setText("Q" + (currentIndex + 1) + ": " + q.question);

        selectedOption = -1;
        submitButton.setEnabled(false);
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(q.options[i]);
            optionButtons[i].setForeground(Color.WHITE);
            optionButtons[i].repaint();
        }

        timeLeft = 10;
        progressAngle = 360;
        blinkState = false;

        if (countdownTimer != null) countdownTimer.stop();
        countdownTimer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                progressAngle = (int) ((timeLeft / 10.0) * 360);
                blinkState = timeLeft <= 4 && !blinkState;
                frame.repaint();
                if (timeLeft <= 0) {
                    countdownTimer.stop();
                    checkAnswer();
                }
            }
        });
        countdownTimer.start();
    }

    private void checkAnswer() {
        if (countdownTimer != null) countdownTimer.stop();

        userAnswers.add(selectedOption);
        Question q = questions.get(currentIndex);

        if (selectedOption == -1) {
            JOptionPane.showMessageDialog(frame, "⏰ Time's up or no answer selected! Treated as incorrect.");
        } else if (q.isCorrect(selectedOption)) {
            JOptionPane.showMessageDialog(frame, "✅ Correct!");
            score++;
        } else {
            JOptionPane.showMessageDialog(frame, "❌ Wrong! Correct answer: " + (q.correctIndex + 1));
        }

        currentIndex++;
        showQuestion();
    }
}