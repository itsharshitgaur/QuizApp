public class QuizApp {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            QuizManager quizManager = new QuizManager("questions.txt", "leaderboard.txt");
            quizManager.startQuiz();
        });
    }
}
