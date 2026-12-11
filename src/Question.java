
public class Question {
    String question;
    String[] options;
    int correctIndex;
    String difficulty;

    public Question(String question, String[] options, int correctIndex, String difficulty) {
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
        this.difficulty = difficulty;
    }

    public boolean isCorrect(int choice) {
        return choice == correctIndex;
    }
}
