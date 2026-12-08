import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** A Java 8 Swing version of the Word Scramble game. */
public class WordScrambleGUI extends JFrame {
    private static final int ROUNDS_PER_GAME = 6;
    private static final int ROUND_SECONDS = 45;
    private static final Path HIGH_SCORE_FILE = Paths.get("highscore.txt");
    private static final Color NAVY = new Color(31, 49, 77);
    private static final Color GREEN = new Color(35, 130, 77);
    private static final Color RED = new Color(190, 54, 54);

    private final JLabel roundLabel = new JLabel();
    private final JLabel scoreLabel = new JLabel();
    private final JLabel timerLabel = new JLabel();
    private final JLabel categoryLabel = new JLabel();
    private final JLabel scrambleLabel = new JLabel();
    private final JLabel feedbackLabel = new JLabel("Enter the word and press Check.");
    private final JTextField answerField = new JTextField();
    private final JButton checkButton = new JButton("Check answer");
    private final JButton hintButton = new JButton("Hint");
    private final Timer countdown;
    private final List<Word> deck = createWords();

    private Word currentWord;
    private int round;
    private int score;
    private int streak;
    private int secondsLeft;
    private int hintsUsed;
    private int highScore;

    public WordScrambleGUI() {
        super("Word Scramble");
        highScore = loadHighScore();
        countdown = new Timer(1000, this::tick);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 440));
        buildInterface();
        startNewGame();
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        root.setBackground(Color.WHITE);
        setContentPane(root);

        JLabel title = makeLabel("WORD SCRAMBLE", 28, NAVY);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel(new GridLayout(5, 1, 8, 8));
        center.setOpaque(false);
        categoryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        scrambleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        scrambleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        feedbackLabel.setHorizontalAlignment(SwingConstants.CENTER);
        feedbackLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));

        answerField.setHorizontalAlignment(SwingConstants.CENTER);
        answerField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        answerField.addActionListener(this::checkAnswer);

        center.add(categoryLabel);
        center.add(scrambleLabel);
        center.add(answerField);
        center.add(feedbackLabel);
        root.add(center, BorderLayout.CENTER);

        JPanel topBar = new JPanel(new GridLayout(1, 3));
        topBar.setOpaque(false);
        roundLabel.setHorizontalAlignment(SwingConstants.LEFT);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topBar.add(roundLabel);
        topBar.add(scoreLabel);
        topBar.add(timerLabel);
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 8));
        header.setOpaque(false);
        header.add(title);
        header.add(topBar);
        root.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        checkButton.addActionListener(this::checkAnswer);
        hintButton.addActionListener(this::showHint);
        JButton newGameButton = new JButton("New game");
        newGameButton.addActionListener(event -> startNewGame());
        controls.add(checkButton);
        controls.add(hintButton);
        controls.add(newGameButton);
        root.add(controls, BorderLayout.SOUTH);
    }

    private void startNewGame() {
        Collections.shuffle(deck);
        round = 0;
        score = 0;
        streak = 0;
        nextRound();
    }

    private void nextRound() {
        if (round >= ROUNDS_PER_GAME) {
            finishGame();
            return;
        }
        currentWord = deck.get(round++);
        hintsUsed = 0;
        secondsLeft = ROUND_SECONDS;
        answerField.setText("");
        answerField.setEnabled(true);
        checkButton.setEnabled(true);
        hintButton.setEnabled(true);
        feedbackLabel.setForeground(NAVY);
        feedbackLabel.setText("Enter the word and press Check.");
        categoryLabel.setText("Category: " + currentWord.category);
        scrambleLabel.setText(scramble(currentWord.answer));
        updateHeader();
        countdown.restart();
        answerField.requestFocusInWindow();
    }

    private void tick(ActionEvent event) {
        secondsLeft--;
        updateHeader();
        if (secondsLeft <= 0) {
            countdown.stop();
            streak = 0;
            feedbackLabel.setForeground(RED);
            feedbackLabel.setText("Time's up! The word was " + currentWord.answer + ".");
            pauseThenNextRound();
        }
    }

    private void checkAnswer(ActionEvent event) {
        String answer = answerField.getText().trim();
        if (answer.isEmpty()) {
            feedbackLabel.setForeground(RED);
            feedbackLabel.setText("Type an answer first.");
            return;
        }
        if (answer.equalsIgnoreCase(currentWord.answer)) {
            countdown.stop();
            streak++;
            int points = Math.max(5, currentWord.answer.length() * 10 + secondsLeft + Math.min(streak - 1, 3) * 5 - hintsUsed * 10);
            score += points;
            feedbackLabel.setForeground(GREEN);
            feedbackLabel.setText("Correct! +" + points + " points. Streak: " + streak + ".");
            pauseThenNextRound();
        } else {
            feedbackLabel.setForeground(RED);
            feedbackLabel.setText("Not quite. Try again or use a hint.");
        }
    }

    private void showHint(ActionEvent event) {
        hintsUsed++;
        if (hintsUsed == 1) {
            feedbackLabel.setForeground(NAVY);
            feedbackLabel.setText("Hint: the word has " + currentWord.answer.length() + " letters. (-10 points)");
        } else if (hintsUsed == 2) {
            feedbackLabel.setForeground(NAVY);
            feedbackLabel.setText("Hint: it starts with '" + currentWord.answer.charAt(0) + "'. (-10 points)");
            hintButton.setEnabled(false);
        }
    }

    private void pauseThenNextRound() {
        answerField.setEnabled(false);
        checkButton.setEnabled(false);
        hintButton.setEnabled(false);
        Timer pause = new Timer(1600, event -> nextRound());
        pause.setRepeats(false);
        pause.start();
    }

    private void finishGame() {
        countdown.stop();
        if (score > highScore) {
            highScore = score;
            saveHighScore(highScore);
            JOptionPane.showMessageDialog(this, "New high score: " + score + "!", "Great work", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Final score: " + score + "\nHigh score: " + highScore, "Game complete", JOptionPane.INFORMATION_MESSAGE);
        }
        startNewGame();
    }

    private void updateHeader() {
        roundLabel.setText("Round " + round + " / " + ROUNDS_PER_GAME);
        scoreLabel.setText("Score: " + score + "   High: " + highScore);
        timerLabel.setText("Time: " + secondsLeft + "s");
        timerLabel.setForeground(secondsLeft <= 10 ? RED : NAVY);
    }

    private static JLabel makeLabel(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    private static String scramble(String word) {
        List<String> letters = new ArrayList<String>(Arrays.asList(word.split("")));
        String scrambled = word;
        Random random = new Random();
        while (scrambled.equalsIgnoreCase(word)) {
            Collections.shuffle(letters, random);
            scrambled = join(letters);
        }
        return scrambled;
    }

    private static String join(List<String> values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            builder.append(value);
        }
        return builder.toString();
    }

    private static List<Word> createWords() {
        return new ArrayList<Word>(Arrays.asList(
            new Word("language", "Learning"), new Word("puzzle", "Games"),
            new Word("keyboard", "Technology"), new Word("planet", "Science"),
            new Word("library", "Places"), new Word("adventure", "Activities"),
            new Word("elephant", "Animals"), new Word("mountain", "Nature"),
            new Word("triangle", "Shapes"), new Word("computer", "Technology")
        ));
    }

    private static int loadHighScore() {
        try {
            if (Files.exists(HIGH_SCORE_FILE)) {
                return Integer.parseInt(new String(Files.readAllBytes(HIGH_SCORE_FILE), StandardCharsets.UTF_8).trim());
            }
        } catch (IOException | NumberFormatException ignored) {
            // A missing or invalid score file simply starts at zero.
        }
        return 0;
    }

    private static void saveHighScore(int value) {
        try {
            Files.write(HIGH_SCORE_FILE, Integer.toString(value).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
            // The game remains playable if saving fails.
        }
    }

    private static final class Word {
        private final String answer;
        private final String category;

        private Word(String answer, String category) {
            this.answer = answer;
            this.category = category;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WordScrambleGUI().setVisible(true));
    }
}
