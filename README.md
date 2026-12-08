# Word Scramble

A beginner-friendly Java console game where players rearrange scrambled letters into meaningful words.

## Features

- Six timed rounds per game (45 seconds per round)
- Instant feedback for correct and incorrect answers
- Two hints per round: reveals the word length, then its first letter
- Score, streak bonus, and locally saved high score
- Randomized word order and letter shuffling using `Collections.shuffle`
- A desktop Swing version with buttons, live timer, and colored feedback

## Run it

You need a Java Development Kit (JDK) installed. From this project folder, run:

```powershell
javac -d out src\WordScrambleGame.java
java -cp out WordScrambleGame
```

### Run the desktop game

```powershell
javac -d out src\WordScrambleGUI.java
java -cp out WordScrambleGUI
```

`WordScrambleGUI.java` uses Swing: `JLabel` shows game information, `JTextField` collects an answer, `JButton` triggers actions, and a Swing `Timer` decrements the round clock every second.

## How it works

1. The game stores words in a `List<Word>`.
2. `scramble()` converts a word into a list of characters and calls `Collections.shuffle()` to randomize their order.
3. Each round records its start time with `System.nanoTime()` and checks the elapsed time after your answer.
4. Correct answers earn points based on the word length, remaining time, and current streak.
5. The best score is saved to `highscore.txt` beside the game (this file is intentionally not committed).

## Try changing it

- Add words in `createWords()`.
- Change `ROUND_SECONDS` or `ROUNDS_PER_GAME` near the top of the program.
- Adjust points in `pointsFor()`.
