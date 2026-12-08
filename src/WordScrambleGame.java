import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** A small console game for practicing Java strings, collections, and control flow. */
public class WordScrambleGame {
    private static final int ROUNDS_PER_GAME = 6;
    private static final int ROUND_SECONDS = 45;
    private static final Path HIGH_SCORE_FILE = Paths.get("highscore.txt");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int highScore = loadHighScore();

        System.out.println("====================================");
        System.out.println("          WORD SCRAMBLE GAME");
        System.out.println("====================================");
        System.out.println("Unscramble each word before time expires.");
        System.out.println("Type H for a hint, or Q to end the game.");
        System.out.println("Current high score: " + highScore + "\n");

        boolean playAgain = true;
        while (playAgain) {
            int score = playGame(scanner);
            if (score > highScore) {
                highScore = score;
                saveHighScore(highScore);
                System.out.println("New high score! " + highScore);
            } else {
                System.out.println("High score remains: " + highScore);
            }

            System.out.print("Play again? (y/n): ");
            playAgain = scanner.nextLine().trim().equalsIgnoreCase("y");
            System.out.println();
        }

        System.out.println("Thanks for playing. Keep practicing!");
        scanner.close();
    }

    private static int playGame(Scanner scanner) {
        List<Word> deck = createWords();
        Collections.shuffle(deck); // Randomizes the round order.
        int score = 0;
        int streak = 0;

        for (int round = 0; round < Math.min(ROUNDS_PER_GAME, deck.size()); round++) {
            Word word = deck.get(round);
            String scrambled = scramble(word.answer);
            boolean firstHintUsed = false;
            boolean secondHintUsed = false;
            long start = System.nanoTime();

            System.out.println("Round " + (round + 1) + " of " + ROUNDS_PER_GAME);
            System.out.println("Category: " + word.category);
            System.out.println("Scrambled letters: " + scrambled);

            while (true) {
                System.out.print("Your answer: ");
                String answer = scanner.nextLine().trim();
                long secondsUsed = (System.nanoTime() - start) / 1_000_000_000L;

                if (secondsUsed > ROUND_SECONDS) {
                    System.out.println("Time's up! The word was: " + word.answer);
                    streak = 0;
                    break;
                }
                if (answer.equalsIgnoreCase("q")) {
                    System.out.println("Game ended early. Score: " + score);
                    return score;
                }
                if (answer.equalsIgnoreCase("h")) {
                    if (!firstHintUsed) {
                        System.out.println("Hint: the word has " + word.answer.length() + " letters.");
                        firstHintUsed = true;
                    } else if (!secondHintUsed) {
                        System.out.println("Hint: the word starts with '" + word.answer.charAt(0) + "'.");
                        secondHintUsed = true;
                    } else {
                        System.out.println("No hints left this round.");
                    }
                    continue;
                }
                if (answer.equalsIgnoreCase(word.answer)) {
                    streak++;
                    int points = pointsFor(word.answer.length(), secondsUsed, streak, firstHintUsed, secondHintUsed);
                    score += points;
                    System.out.println("Correct! +" + points + " points. Streak: " + streak + ".\n");
                    break;
                }

                System.out.println("Not quite—try again, or type H for a hint.");
            }
        }

        System.out.println("Game complete! Final score: " + score);
        return score;
    }

    /** Uses a character list so Collections.shuffle can rearrange the letters. */
    private static String scramble(String word) {
        List<String> letters = new ArrayList<>(Arrays.asList(word.split("")));
        String scrambled;
        do {
            Collections.shuffle(letters);
            scrambled = String.join("", letters);
        } while (scrambled.equalsIgnoreCase(word));
        return scrambled;
    }

    private static int pointsFor(int length, long secondsUsed, int streak, boolean firstHint, boolean secondHint) {
        int base = length * 10;
        int speedBonus = Math.max(0, ROUND_SECONDS - (int) secondsUsed);
        int streakBonus = Math.min(streak - 1, 3) * 5;
        int hintPenalty = (firstHint ? 10 : 0) + (secondHint ? 10 : 0);
        return Math.max(5, base + speedBonus + streakBonus - hintPenalty);
    }

    private static List<Word> createWords() {
        return new ArrayList<>(Arrays.asList(
            new Word("language", "Learning"),
            new Word("puzzle", "Games"),
            new Word("keyboard", "Technology"),
            new Word("planet", "Science"),
            new Word("library", "Places"),
            new Word("adventure", "Activities"),
            new Word("elephant", "Animals"),
            new Word("mountain", "Nature"),
            new Word("triangle", "Shapes"),
            new Word("computer", "Technology")
        ));
    }

    private static int loadHighScore() {
        try {
            if (Files.exists(HIGH_SCORE_FILE)) {
                return Integer.parseInt(new String(Files.readAllBytes(HIGH_SCORE_FILE), StandardCharsets.UTF_8).trim());
            }
        } catch (IOException | NumberFormatException exception) {
            System.out.println("Could not read saved high score; starting at 0.");
        }
        return 0;
    }

    private static void saveHighScore(int score) {
        try {
            Files.write(HIGH_SCORE_FILE, Integer.toString(score).getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            System.out.println("Could not save the high score.");
        }
    }

    private static final class Word {
        private final String answer;
        private final String category;

        private Word(String answer, String category) {
            this.answer = answer.toLowerCase(Locale.ROOT);
            this.category = category;
        }
    }
}
