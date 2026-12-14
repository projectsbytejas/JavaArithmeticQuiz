# Arithmetic Quiz Game (Java)

An interactive, console-based arithmetic quiz with three difficulty tiers, a
scoring system with streak bonuses, a per-question timer on the hardest tier,
and a high-score leaderboard saved to a file.

Written in **pure Java**: no external libraries, no build tools. It compiles
with the plain `javac` command and also with Java 8, so it runs on most
college lab computers.

---

## Table of contents

1. [What the game does](#1-what-the-game-does)
2. [How to run it](#2-how-to-run-it)
3. [Difficulty tiers](#3-difficulty-tiers)
4. [Scoring rules](#4-scoring-rules)
5. [Project structure](#5-project-structure)
6. [How the program works](#6-how-the-program-works)
7. [Class-by-class explanation](#7-class-by-class-explanation)
8. [Java concepts used](#8-java-concepts-used)
9. [Design decisions and why](#9-design-decisions-and-why)
10. [Testing](#10-testing)
11. [Known limitations and future improvements](#11-known-limitations-and-future-improvements)
12. [Questions your teacher might ask](#12-questions-your-teacher-might-ask)

---

## 1. What the game does

1. The player enters a name.
2. From the main menu the player chooses **Play**, **How to play**, **High scores** or **Quit**.
3. When playing, the player picks a difficulty. A round is **10 random questions**.
4. Each answer is checked straight away, the score and streak are updated, and
   at the end a summary is shown (correct answers, accuracy, best streak, score).
5. A finished round is saved to the leaderboard if it is among the **top 5 for that tier**.

Example of a question on screen:

```
Question 4 of 10   [Score: 60 | Streak: 3]
    12 x 7 = ?
Your answer (q to quit): 84
Correct! +20 points + 10 streak bonus
```

## 2. How to run it

You need the **JDK** (Java Development Kit), version 8 or newer. To check, open
a terminal and type `javac -version`.

**Windows:** double-click `run.bat`.
**Linux / macOS:** in a terminal, inside the project folder, type `sh run.sh`.

**By hand (works everywhere):**

```
mkdir out
javac -d out src/*.java        (on Windows use:  javac -d out src\*.java)
java -cp out Main
```

What the commands mean:
- `javac -d out src/*.java` compiles every `.java` file in `src` and puts the compiled `.class` files in the folder `out`.
- `java -cp out Main` starts the program. `-cp out` ("classpath") tells Java where the compiled classes are, and `Main` is the class that contains the `main` method.

The leaderboard is stored in a file called `highscores.txt`, created in the
folder you run the program from. Delete that file to reset all scores.

## 3. Difficulty tiers

All tier rules live in one place, the `Difficulty` enum.

| | Easy | Medium | Hard |
|---|---|---|---|
| Operators | `+` `-` | `+` `-` `x` | `+` `-` `x` `/` |
| Numbers for `+` and `-` | 1 to 10 | 1 to 50 | 1 to 100 |
| Numbers for `x` and `/` | n/a | 2 to 10 | 2 to 12 |
| Time limit per question | none | none | **15 seconds** |
| Base points per correct answer | 10 | 20 | 30 |
| Questions per round | 10 | 10 | 10 |

The multiplication and division numbers are kept small (times-table size) on
purpose, because `87 x 93` is not a reasonable mental-maths question.

**Fairness rules that every generated question follows:**
- Subtraction never gives a negative answer.
- Division always gives a whole number (no remainders).
- The same question is not repeated within one round.

## 4. Scoring rules

- A correct answer earns the tier's base points (10 / 20 / 30).
- From the **3rd correct answer in a row**, each correct answer earns **50% extra**.
- A wrong answer, or a too-slow answer on Hard, earns 0 and **resets the streak**.
- Quitting a round early (typing `q`) shows the summary but **does not save the score**.
- Only rounds with a score above 0 can enter the leaderboard.

Worked example, a perfect Hard round: the first 2 answers give 30 each (60),
the remaining 8 give 30 + 15 bonus = 45 each (360). Total = **420**, the
maximum possible score on Hard. The maximum for every tier is in the table
below.

| Tier | Maximum score (10/10 correct) |
|---|---|
| Easy | 2 x 10 + 8 x 15 = **140** |
| Medium | 2 x 20 + 8 x 30 = **280** |
| Hard | 2 x 30 + 8 x 45 = **420** |

## 5. Project structure

```
ArithmeticQuiz/
├── README.md              <- this document
├── run.sh / run.bat       <- compile and start the game (Linux/Mac / Windows)
├── run-tests.sh / .bat    <- compile and run the self-test
├── src/
│   ├── Main.java              menus and program entry point
│   ├── QuizGame.java          plays one round (questions, answers, score, summary)
│   ├── Difficulty.java        enum: the three tiers and their settings
│   ├── Operator.java          enum: + - x / and how each calculates
│   ├── Question.java          one question and its correct answer
│   ├── QuestionGenerator.java creates random fair questions for a tier
│   ├── ScoreEntry.java        one leaderboard line; reads/writes a file line
│   └── HighScoreManager.java  leaderboard: top 5 per tier, saved in a file
├── test/
│   └── GameSelfTest.java      automatic checks (no libraries needed)
└── out/                   <- compiled .class files (created when you compile)
```

About 1,100 lines of Java in total, including comments and the tests.

## 6. How the program works

### 6.1 Class relationships

```
                         Main  (menus, reads the player's name)
                          |
                          | creates and uses
                          v
        +-----------  QuizGame  (plays one round)  -----------+
        |                  |                                   |
        | asks for         | reads settings from               | saves result to
        | questions        |                                   |
        v                  v                                   v
 QuestionGenerator     Difficulty  <--------------------  HighScoreManager
        |              (enum: EASY/MEDIUM/HARD)                |
        | creates                |                             | stores a list of
        v                        | lists its allowed           v
    Question  ---- uses ----> Operator (enum)              ScoreEntry
```

In words: `Main` shows the menus. When the player chooses to play, `Main` hands
over to `QuizGame`. `QuizGame` asks `QuestionGenerator` for questions (the
generator follows the rules in `Difficulty`), checks the answers, and gives
the final score to `HighScoreManager`, which keeps a list of `ScoreEntry`
objects and saves them to the file.

### 6.2 What happens in one round (flow)

```
Choose difficulty
      |
      v
For question 1..10:
      |-- generate a question (retry if it was already asked)
      |-- show it, start the timer
      |-- read the answer
      |       |-- "q"      -> stop the round early
      |       |-- not a number -> show a message, ask again
      |-- stop the timer
      |-- too slow (Hard)?  -> no points, streak = 0
      |-- correct?          -> streak + 1, add points (+ bonus if streak >= 3)
      |-- wrong?            -> streak = 0, show the right answer
      v
Show the summary
      |
      v
Round finished and score > 0?  -> add to leaderboard (top 5 kept), save file
```

### 6.3 How a question is made (the interesting part)

`QuestionGenerator.generate(tier)` first picks a random operator from the
tier's allowed list, then builds the numbers so the question is always fair:

- **Addition:** two random numbers from 1 to `maxNumber`.
- **Subtraction:** two random numbers, then **swap them if the first is smaller**, so the answer is never negative.
- **Multiplication:** two random "times-table" numbers.
- **Division:** the question is **built backwards**. Choosing a random dividend
  and divisor would usually leave a remainder (for example 47 / 6). So we pick
  the divisor and the answer first, then multiply them to get the dividend:

  ```
  divisor = 7, answer = 9   ->   dividend = 7 x 9 = 63   ->   "63 / 7 = ?"
  ```

  The division is exact by construction, with no "retry until it works" needed.

### 6.4 How the high-score file works

Each line of `highscores.txt` has three comma-separated fields:

```
HARD,Asha,420
EASY,Ravi,95
```

On start-up, `HighScoreManager` reads the file into a list. Whenever a score is
added, it sorts the list (highest first), keeps only the top 5 of each tier, and
writes the whole list back to the file. If the file is missing (first run),
the board simply starts empty. Damaged lines (wrong number of fields, unknown
tier, score that is not a number) are skipped instead of crashing the game.

## 7. Class-by-class explanation

### `Operator` (enum)
The four operations. Each constant stores its **symbol** (`+`, `-`, `x`, `/`)
and has an `apply(left, right)` method that calculates the result. For
division it throws an exception on division by zero or a non-whole result,
which acts as a safety net against bugs in the generator.

### `Difficulty` (enum)
The three tiers. Each constant carries its own settings: largest numbers,
allowed operators, number of questions, time limit, base points. Other classes
read these settings through getters, so **no other class contains
`if (difficulty == HARD)`**. To add a new tier you add one constant here and
the menu and generator pick it up automatically.

### `Question`
Holds one question: first number, operator, second number, and the correct
answer. It is **immutable** (all fields `final`), and the answer is calculated
by `Operator.apply`, so a question can never contain a wrong answer. Provides
`getText()` (e.g. `"12 x 7 = ?"`) and `isCorrect(int)`.

### `QuestionGenerator`
Creates random questions that follow the fairness rules (section 6.3). It
accepts a `Random` object in the constructor so the tests can pass a fixed seed
(`new Random(42)`) and get the same "random" questions on every run.

### `ScoreEntry`
One leaderboard row: player name, difficulty, score. It knows how to convert
itself to a file line (`toFileLine`) and how to read one back (`fromFileLine`,
which returns `null` for a damaged line). `cleanName` makes a name safe to
store: removes commas, trims spaces, limits to 15 characters, and uses
"Player" if the name is empty.

### `HighScoreManager`
The leaderboard. Loads from and saves to the text file, keeps the top 5 per
tier, and returns the best scores for display. File errors are handled so they
never crash the game.

### `QuizGame`
Plays one round: asks the questions, reads and validates answers, measures
time, applies scoring and the streak bonus, prints the summary, and saves the
result. It receives its helper objects (`Scanner`, generator, score manager)
through its constructor instead of creating them itself.

### `Main`
The entry point. Builds the objects, asks for the name, and runs the main-menu
loop. It contains only menu code. All game logic is in the other classes.

## 8. Java concepts used

| Concept | Where it is used |
|---|---|
| **Enums with fields and methods** | `Operator`, `Difficulty` |
| **Classes, objects, constructors** | `Question`, `ScoreEntry`, `QuizGame`, ... |
| **Encapsulation** (`private` fields + getters) | every class |
| **Immutability** (`final` fields) | `Question`, `ScoreEntry` |
| **Collections:** `List`, `ArrayList`, `Set`, `HashSet`, `Map`, `EnumMap` | `HighScoreManager`, `QuizGame`, `Difficulty` |
| **Sorting with a comparator (lambda)** | `HighScoreManager.sortAndTrim` |
| **`Random`** | `QuestionGenerator` |
| **`Scanner` and console input** | `Main`, `QuizGame` |
| **Exception handling** (`try/catch`) | number parsing, file reading/writing |
| **try-with-resources** (auto-closing files) | `HighScoreManager` |
| **File I/O** (`FileReader`, `FileWriter`, `BufferedReader`, `PrintWriter`) | `HighScoreManager` |
| **`switch` statements** | `Operator`, `QuestionGenerator`, `Main` |
| **Loops and menus** | `Main`, `QuizGame` |
| **Timing** (`System.currentTimeMillis`) | `QuizGame` |
| **String formatting** (`printf`, `String.format`) | summary and leaderboard |
| **Static methods and constants** | `Main`, `ScoreEntry` |

## 9. Design decisions and why

**Why enums for `Operator` and `Difficulty`?**
The values are a fixed set. An enum prevents typos (a misspelled string would
only fail at run time, a misspelled enum fails at compile time), and each
constant can carry its own data and behaviour.

**Why is each class so small?**
Every class has one job (this is the *single responsibility principle*).
`QuizGame` plays, `QuestionGenerator` creates, `HighScoreManager` stores. This
makes the code easy to explain, test, and change. For example, replacing the
text file with a database would only change `HighScoreManager`.

**Why is division built backwards?**
To guarantee a whole-number answer without looping until a lucky pair appears.

**Why pass the `Scanner` into `QuizGame` instead of creating a new one?**
Two `Scanner` objects on `System.in` fight each other: the first may read ahead
and swallow input the second then never sees. One shared `Scanner` avoids that
well-known bug.

**Why pass `Random` into the generator?**
So tests can use a fixed seed and get repeatable results, while the real game
uses a normal random seed. This idea is called *dependency injection*.

**Why a plain text file and not a database or serialization?**
It is human-readable (you can open `highscores.txt` in Notepad), simple, and
enough for a mini project.

**Why does an early quit not save the score?**
Otherwise a player could answer one easy question correctly, quit, and get a
"perfect" leaderboard entry.

**Why does the timer check happen after the answer is typed?**
A console program waiting on `nextLine()` cannot easily be interrupted. So we
measure how long the player took and reject the answer if it was over the limit.
(See limitation 1 below.)

## 10. Testing

The project includes `test/GameSelfTest.java`, which needs no libraries. Run it with
`run-tests.bat` (Windows) or `sh run-tests.sh` (Linux/macOS). It runs **50 checks**:

- **Operator and Question:** correct calculations; division by zero and
  non-whole division are rejected.
- **Generator rules:** 5,000 random questions for **each** tier are checked:
  only allowed operators appear, every allowed operator does appear, no
  negative answers, numbers are within range, all divisions are exact.
- **ScoreEntry:** file-line conversion; damaged, empty, `null` and negative-score
  lines are rejected; name cleaning.
- **HighScoreManager:** only 5 kept per tier, sorted highest first, tiers
  are separate, scores survive a reload from the file, damaged lines are
  skipped, and a missing file gives an empty board.

Expected output when everything works:

```
50 checks run, 0 failed.
```

**Full-game testing:** the complete game was also played through its real
menus by a script that types the answers. It confirmed: a perfect Hard round
scores exactly 420; bad input (`abc`, empty, `3.5`) shows a message instead of
crashing; the streak bonus starts on the 3rd correct answer; quitting early
doesn't save the score; a too-slow answer on Hard is rejected; invalid menu
choices are handled; and closing the input mid-game exits cleanly.

## 11. Known limitations and future improvements

**Limitations (be honest about these in the presentation, it shows you understand the code):**

1. **The timer is not enforced live.** The program waits for the player to press
   Enter and *then* checks if the time was exceeded. The player isn't cut off at
   15 seconds. A true countdown needs a second thread. This is a good "future
   work" point.
2. **The leaderboard is local to one folder.** `highscores.txt` is created
   wherever the program is run from, so running from another folder starts a
   new leaderboard.
3. **Console only**, with no graphical interface.
4. **Names are not unique.** Two players can use the same name.
5. **Only whole-number answers**; no decimals or negative-answer questions.

**Future improvements:**
- A live countdown timer using a separate thread
- A Swing or JavaFX graphical interface
- An adaptive mode that raises the difficulty when the player keeps answering correctly
- More operations (powers, percentages, square roots)
- A custom mode where the player picks the operators, number range and question count
- Replace the text file with a database
- Add JUnit tests

## 12. Questions your teacher might ask

**Q: How does your program make sure division questions have whole-number answers?**
A: It builds the question backwards. It picks the divisor and the answer first,
then multiplies them to get the dividend. So `63 / 7` is made from 7 x 9.

**Q: How do the difficulty levels work?**
A: Each level is a constant in the `Difficulty` enum that holds its own
settings (number ranges, allowed operators, time limit, points). The generator
and game just read those settings, so there are no scattered `if` statements.
Adding a new level means adding one line.

**Q: What happens if the user types letters instead of a number?**
A: `Integer.parseInt` would throw a `NumberFormatException`. We catch it in a
`try/catch`, print a message and ask again, so the program never crashes.

**Q: Why use an enum instead of strings or numbers for the operators?**
A: The compiler checks enums, so a typo can't happen, and each operator can
carry its own symbol and its own calculation method.

**Q: How are the high scores saved?**
A: In a text file, one line per score (`HARD,Asha,420`). The file is read when
the program starts and rewritten whenever a score is added. We keep the top 5
per difficulty by sorting with a comparator and trimming the list.

**Q: What if the high-score file is missing or damaged?**
A: A missing file means an empty leaderboard (we catch the `IOException`).
Each line is parsed separately and a bad line is skipped, so one corrupt line
can't break the game.

**Q: What is try-with-resources and why did you use it?**
A: It automatically closes the file when the block ends, even if an error
happens. This prevents leaving files open.

**Q: What is the difference between a class and an object? Show an example.**
A: A class is the blueprint, an object is one thing built from it. `Question` is
the class. The question `12 x 7 = ?` is one object of that class.

**Q: What is encapsulation in your project?**
A: Fields are `private` and accessed through getters. For example a `Question`'s
answer can be read but never changed from outside, so it can't become wrong.

**Q: How do you stop the same question appearing twice in a round?**
A: `QuizGame` stores the text of every asked question in a `HashSet`, which
can't hold duplicates. If the generator makes a repeat, we ask for another one
(up to 20 attempts, to avoid an endless loop).

**Q: How did you test it?**
A: With a self-test program that generates 5,000 questions per tier and checks
every rule, plus tests for the score file. We also played the full game with a
script to check the menus, scoring and timer.

**Q: Why does `QuestionGenerator` take a `Random` in its constructor?**
A: So a test can pass `new Random(42)` and get the same questions every time,
which makes any failure reproducible. The real game uses an unseeded `Random`.

**Q: What would you add if you had more time?**
A: A live countdown timer (needs threads), a graphical interface, and an
adaptive difficulty mode. See section 11.

---

*Suggested split for explaining in a team of 4:* (1) `Main` and the menu flow,
(2) `Difficulty`, `Operator`, `Question`, `QuestionGenerator`, (3) `QuizGame`
and the scoring, (4) `ScoreEntry`, `HighScoreManager`, and testing.

---

## 13. Git pre-commit hook (quality check before every commit)

A **pre-commit hook** is a script that Git runs automatically when you type
`git commit`. If the script fails, Git cancels the commit. Ours is in
`hooks/pre-commit` and blocks two quality problems in the lines you are adding:

1. Leftover debug printing, such as `System.out.println("DEBUG ...")`
2. Tab characters in Java code (the project uses 4 spaces)

**Setup (every teammate, once, after cloning):**

```
sh install-hooks.sh
```

On Windows, run this in **Git Bash** (installed with Git for Windows).
It runs `git config core.hooksPath hooks`, which tells Git to use the shared
`hooks` folder. This step is needed because hooks inside `.git/` are not shared
through GitHub.

**Example of a blocked commit:**

```
COMMIT BLOCKED: leftover debug print found (System.out.println("DEBUG...).
    +   System.out.println("DEBUG x = " + x);
    Remove it, then commit again.
```

---

## 14. Continuous integration (GitHub Actions)

`.github/workflows/test.yml` runs on **every push and pull request**. GitHub
starts a fresh Linux machine, installs Java 17, compiles the game and runs
`GameSelfTest`. A green tick means all 50 checks passed; a red cross means
something broke. Look at the **Actions** tab on GitHub to see the results.

`.github/pull_request_template.md` pre-fills every new pull request with a
short checklist (what changed, how it was tested). `.gitattributes` keeps
script line endings correct when teammates use Windows.
