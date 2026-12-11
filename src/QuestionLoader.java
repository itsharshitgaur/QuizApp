import java.io.*;
import java.util.*;

public class QuestionLoader {

    public static List<Question> loadQuestions(String filename) {
        List<Question> questions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                String difficulty = parts[0];
                String questionText = parts[1];
                String[] originalOptions = Arrays.copyOfRange(parts, 2, 6);
                int correctIndex = Integer.parseInt(parts[6]) - 1;

                // Shuffle options and adjust correct index
                List<String> optionList = new ArrayList<>(Arrays.asList(originalOptions));
                String correctAnswer = originalOptions[correctIndex];
                Collections.shuffle(optionList);

                int newCorrectIndex = optionList.indexOf(correctAnswer);
                String[] shuffledOptions = optionList.toArray(new String[0]);

                questions.add(new Question(questionText, shuffledOptions, newCorrectIndex, difficulty));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return questions;
    }

    public static List<Question> filterQuestions(List<Question> questions, String difficulty) {
        if (difficulty == null || difficulty.equalsIgnoreCase("All")) {
            return new ArrayList<>(questions);
        }

        List<Question> filtered = new ArrayList<>();
        for (Question q : questions) {
            if (q.difficulty.equalsIgnoreCase(difficulty)) {
                filtered.add(q);
            }
        }
        return filtered;
    }
}