import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner; 
import java.util.ArrayList;
import org.json.JSONObject;
import org.json.JSONArray;

// API used: Open Trivia Database
// JSON libarary: json-20260814.jar ( included in the project folder lib)

public class TriviaGame {

  // Gets users input and starts the trivia game. 
  public static void main(String[] args) throws Exception {
    Scanner scanner = new Scanner(System.in);
   
    System.out.println("Welcome to the Trivia Game!");

    System.out.print("How many questions would you like? ");
    int numQuestions = scanner.nextInt();

    // Makes sure the number of questions us between 1 and 50.
    while (numQuestions < 1 || numQuestions > 50) {
      System.out.print("Please enter a number between 1 and 50: ");
      numQuestions = scanner.nextInt();
    }

    System.out.print("Choose a difficulty level (easy, medium, hard): ");
    String difficulty = scanner.next();

    // Makes sure the user enetrs a valid difficulty level.
    while (!difficulty.equals("easy") && !difficulty.equals("medium") && !difficulty.equals("hard")) {
      System.out.print("Please enter easy, medium, or hard: ");
      difficulty = scanner.next();
    }

    // Creates the URL based on the users choices.
    String url = "https://opentdb.com/api.php?amount=" + numQuestions + "&difficulty=" + difficulty + "&type=multiple";
    
    getQuestions(url, scanner);
    scanner.close();

  }

  // retrieves questions from the API and runs the trivia game.
  public static void getQuestions(String url, Scanner scanner) throws Exception {
    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    
    // Checks if the API request was successful.
    if (response.statusCode() == 200) {
      JSONObject jsonResponse = new JSONObject(response.body());
      JSONArray results = jsonResponse.getJSONArray("results");

      // Checks if any questions were received.
      if (results.length() == 0) {
        System.out.println("No trivia questions recieved. Please try again");
        return;
      }

      int score = 0;

      // Gpes through each trivia question.
      for (int i = 0; i < results.length(); i++) {
        JSONObject item = results.getJSONObject(i);

        String question = cleanText(item.getString("question"));
        String correctAnswer = cleanText(item.getString("correct_answer"));

        JSONArray incorrectAnswers = item.getJSONArray("incorrect_answers");

        System.out.println("\nQuestion " + (i + 1) + ": ");
        System.out.println(question);

        ArrayList<String> answers = new ArrayList<>();

        // Adds the incorrect answers to the ArrayList of answers.
        for (int j = 0; j < incorrectAnswers.length(); j++) {
          answers.add(cleanText(incorrectAnswers.getString(j)));
        }

        // Changes the position of the correct answer for each question.
        int correctPosition = i % (answers.size() + 1);
        answers.add(correctPosition, correctAnswer);

        displayAnswers(answers);

        System.out.print("Enter your answer (1-4): ");
        int userAnswer = scanner.nextInt();

        // Makes sure the user enters a valid answer between 1 and 4.
        while (userAnswer < 1 || userAnswer > 4) {
          System.out.print("Please enter a number between 1 and 4: ");
          userAnswer = scanner.nextInt();
        }

        // Adds one point if the user answers correctly.
        if (checkAnswer(userAnswer, correctPosition, correctAnswer)) {
          score++;
        }

        System.out.println();
      }

      displayScore(score, results.length());

    } else {
      System.out.println("Data not recieved. Status code: " + response.statusCode());
    }
  }

  // Displays the players final score.
  public static void displayScore(int score, int totalQuestions) {
    System.out.println("Game Over!");
    System.out.println("Your final score is: " + score + " out of " + totalQuestions);
    System.out.println("Thank you for playing!");
  }

  // Displays the numbered answer choices.
  public static void displayAnswers(ArrayList<String> answers) {
    for (int j = 0; j < answers.size(); j++) {
      System.out.println((j + 1) + ". " + answers.get(j));
    }
  }

  // Checks if the players answer is correct.
  public static boolean checkAnswer(int userAnswer, int correctPosition, String correctAnswer) {
    if (userAnswer == correctPosition + 1) {
      System.out.println("Correct!");
      return true;
    } else {
      System.out.println("Incorrect! The correct answer was: " + correctAnswer);
      return false;
    }
  }

  // Cleans up the text received from the API to make it readable.
  public static String cleanText(String text) {
    text = text.replace("&quot;", "\"");
    text = text.replace("&#039;", "'");
    text = text.replace("&rsquo;", "'");
    text = text.replace("&amp;", "&");
    text = text.replace("&eacute;", "é");

    return text;
  }

}
