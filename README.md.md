# Task for V: Add Clear high scores menu option

| | |
|---|---|
| **Your branch** | `feature/clear-scores` |
| **Your pull request** | "Add Clear high scores menu option" |
| **Who reviews your PR** | A |
| **Whose PR you review** | A |
| **Tests must end with** | `52 checks run, 0 failed.` |
| **Time needed** | about 30 to 45 minutes |

**Use this file as your complete instruction sheet.** Do the sections in order (0 to 10).
Everything you need is here, including the project background, so you can also give this
file to Claude or ChatGPT together with the project folder if you get stuck.

## 0. Context: what this project is (read this first)

**Arithmetic Quiz Game** is a console game written in pure Java (no libraries).
The player picks a difficulty (Easy / Medium / Hard), answers 10 random
arithmetic questions, earns points (with a streak bonus), and the best 5 scores
per difficulty are saved to a file called `highscores.txt`.

It is our team project for the **Git and GitHub lab**, so besides the code, the
way we work matters: **feature branch, meaningful commits, pull request, a
teammate's review, then merge into `main`.** Follow every step below.

**Team:** the owner (repo owner, merges PRs), R, A, V. Each of R, A and V makes one small
improvement on their own branch.

### Files in the repo

```
src/Main.java              menus + program entry point
src/QuizGame.java          plays one round: questions, answers, scoring, summary
src/Difficulty.java        enum: the difficulty tiers and their settings
src/Operator.java          enum: + - x /  and how each calculates
src/Question.java          one question and its correct answer
src/QuestionGenerator.java makes random fair questions for a tier
src/ScoreEntry.java        one leaderboard line (read/write a file line)
src/HighScoreManager.java  leaderboard: top 5 per tier, saved in a file
test/GameSelfTest.java     automatic checks (no libraries, prints "N checks run, 0 failed.")
hooks/pre-commit           blocks commits with debug prints or tab characters
install-hooks.sh           turns the hook on (run once)
run.sh / run.bat           compile + play the game
run-tests.sh / .bat        compile + run the self-test
README.md                  full documentation of the project
```

### Rules of the code (so your change fits in)

- Indent with **4 spaces. Never use the Tab key** (the pre-commit hook blocks tabs).
- Never leave `System.out.println("DEBUG ...")` in your code (also blocked by the hook).
- Fields are `private`, with getters. Keep the same style and comments as the surrounding code.
- All tests must pass: `sh run-tests.sh` (or `run-tests.bat`) must end with `0 failed`.
- You need the **JDK** (check with `javac -version`) and **Git**. On Windows, use **Git Bash** for the commands below.

## 1. One-time setup

Accept the GitHub invitation to the repo (check your email or the repo's page), then:

```
git clone https://github.com/<OWNER-USERNAME>/<REPO-NAME>.git
cd <REPO-NAME>
sh install-hooks.sh
```

Check that the hook is on: `git config core.hooksPath` should print `hooks`.
Check that the game works before you change anything:

```
sh run-tests.sh      # expect: 50 checks run, 0 failed.
sh run.sh            # play a few questions, type q to quit  (Windows: run.bat)
```

## 2. Create your branch

Always start from an up-to-date `main`:

```
git checkout main
git pull
git checkout -b feature/clear-scores
```

## 3. The task: add a "Clear high scores" menu option

**Goal:** a new main-menu option that deletes all saved scores, but only after the player
confirms with `y`, so scores are not lost by accident.

**After** (what the player must see):

```
MAIN MENU
  1. Play
  2. How to play
  3. High scores
  4. Clear high scores
  5. Quit
Your choice: 4
This deletes ALL high scores. Are you sure? (y/n): y
High scores cleared.
```
Typing anything other than `y` prints `Cancelled. Scores were not changed.`

### Edit 1: `src/HighScoreManager.java`

Find the comment line `/** The best scores for one difficulty, highest first (a copy of the list). */`
and add this method **above** it:
```java
    /** Removes every score from the leaderboard and saves the (now empty) file. */
    public void clearAll() {
        entries.clear();
        save();
    }

```

### Edit 2: `src/Main.java` (the menu text)

In `printMainMenu`, find:
```java
        System.out.println("  4. Quit");
```
Replace with:
```java
        System.out.println("  4. Clear high scores");
        System.out.println("  5. Quit");
```

### Edit 3: `src/Main.java` (the switch in `main`)

Find:
```java
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Please choose 1, 2, 3 or 4.");
```
Replace with:
```java
                case "4":
                    confirmAndClearScores(scanner, highScores);
                    break;
                case "5":
                    running = false;
                    break;
                default:
                    System.out.println("Please choose 1, 2, 3, 4 or 5.");
```

### Edit 4: `src/Main.java` (new method)

Find the comment block that starts `// Text screens and input helpers` (it has a line of dashes
above it). Add this method **above that block**, below `printHighScores`:
```java
    /** Asks "Are you sure?" and only clears the leaderboard if the player types y. */
    private static void confirmAndClearScores(Scanner scanner, HighScoreManager highScores) {
        System.out.print("This deletes ALL high scores. Are you sure? (y/n): ");
        String answer = readLine(scanner);
        if (answer != null && answer.equalsIgnoreCase("y")) {
            highScores.clearAll();
            System.out.println("High scores cleared.");
        } else {
            System.out.println("Cancelled. Scores were not changed.");
        }
    }

```

### Edit 5: `test/GameSelfTest.java` (a new automatic test)

In `main`, find `testDamagedScoreFile();` and add a line under it:
```java
        testDamagedScoreFile();
        testClearAll();
```
Then add this new method just **above** `private static void testDamagedScoreFile()`:
```java
    private static void testClearAll() throws IOException {
        File file = File.createTempFile("quiz-clear", ".txt");
        file.deleteOnExit();
        HighScoreManager manager = new HighScoreManager(file.getPath());
        manager.addScore("Asha", Difficulty.EASY, 50);
        manager.addScore("Ravi", Difficulty.HARD, 90);
        manager.clearAll();
        check("clearAll empties every tier",
                manager.getTopScores(Difficulty.EASY).isEmpty()
                        && manager.getTopScores(Difficulty.HARD).isEmpty());
        HighScoreManager reloaded = new HighScoreManager(file.getPath());
        check("cleared board stays empty after reload",
                reloaded.getTopScores(Difficulty.EASY).isEmpty()
                        && reloaded.getTopScores(Difficulty.HARD).isEmpty());
    }

```

### Edit 6: `README.md` (documentation)

In **section 1 (What the game does)**, find the line
`2. From the main menu the player chooses **Play**, **How to play**, **High scores** or **Quit**.`
and change it to:
```
2. From the main menu the player chooses **Play**, **How to play**, **High scores**, **Clear high scores** or **Quit**.
```

## 4. Test it

1. `sh run-tests.sh` must say **`52 checks run, 0 failed.`** (your 2 new checks added).
2. Play it with `sh run.sh`:
   - Play a full Easy round and score above 0, then open **3. High scores**: your score is listed.
   - Choose **4**, type `n`: the scores are still there.
   - Choose **4**, type `y`: **3. High scores** now shows "(no scores yet)".
   - Quit and start again: scores are still empty (the file was emptied too).

## 5. Commit

Check what you changed, then commit in **small steps with clear messages**
(2 to 3 commits look much better to the teacher than one huge one):

```
git status
git add <file(s) for this step>
git commit -m "<message>"
```

Suggested commits:

1. After Edit 1 and 5: `git commit -m "Add HighScoreManager.clearAll with a self-test"`
2. After Edits 2 to 4: `git commit -m "Add Clear high scores option with confirmation to the menu"`
3. After Edit 6: `git commit -m "Mention Clear high scores in README"`

If the hook blocks a commit it prints `COMMIT BLOCKED` and why. Fix the problem
(remove the debug print / replace tabs with 4 spaces), `git add` again, and commit again.
**Do not use `--no-verify`.**

## 6. Push and open the Pull Request

```
git push -u origin feature/clear-scores
```

Open the repo on GitHub, click **Compare & pull request** (the yellow banner), then:

- **Title:** `Add Clear high scores menu option`
- **Description:** the template appears automatically. Fill it in. Example:

```
## What does this PR change?
Adds a "Clear high scores" option to the main menu. It asks "Are you sure? (y/n)" and only deletes the scores on y. Quit moves to option 5.

## Why?
Lets players reset the leaderboard without finding and deleting highscores.txt by hand.

## How did you test it?
- [x] sh run-tests.sh ends with 0 failed (52 checks, 2 new for clearAll)
- [x] Tried n (scores kept) and y (scores gone, also after restarting the game)

## Files changed
src/HighScoreManager.java, src/Main.java, test/GameSelfTest.java, README.md
```

- **Reviewers** (right side): choose **A**.
- Click **Create pull request**. Wait for the green tick from the "Build and test" check.

## 7. Your review duty: you review **A**'s pull request

Nobody reviews their own work. Open A's PR, go to **Files changed**, and:

- Does `clearAll()` call `save()`, so the **file** is emptied and not just the list in memory?
- Does anything other than `y` cancel? (Try pressing just Enter.)
- Check out the branch and test it: `git fetch && git checkout feature/clear-scores && sh run.sh`.
- Leave **at least one real comment** (click the blue `+` next to a line). Good comments ask a
  question or suggest an improvement. "LGTM" alone is not enough for the lab.
- Click **Review changes** then **Approve** (or **Request changes** if something is wrong).

## 8. After review

- If your reviewer asks for changes: fix them on **the same branch**, commit, and `git push`.
  The PR updates by itself. Reply to each comment ("Done, changed to ...").
- When your PR is **approved and the check is green**, the owner clicks **Merge pull request**.
- Afterwards, update your copy: `git checkout main && git pull`.

## 9. If something goes wrong

| Problem | Fix |
|---|---|
| `COMMIT BLOCKED` | Read the message; remove the debug print or replace tabs with 4 spaces; commit again |
| `sh install-hooks.sh` not found / `\r` error | Use **Git Bash** on Windows and run it from the repo folder |
| Tests fail after your change | Read the `FAIL:` line; it names the rule that broke. Fix, rerun |
| Red cross on the PR | Click **Details** next to the failed check to see the same error as in your terminal |
| "merge conflict" when merging | Run `git checkout main && git pull`, then `git checkout feature/clear-scores && git merge main`, open the marked files, keep both changes, then `git add` them, `git commit`, `git push`. Ask the owner for help the first time |
| You committed on `main` by mistake | Don't push. Tell the owner, or run `git branch feature/clear-scores` then `git reset --hard origin/main` and continue on your branch |

## 10. Fallback: sharing your work as a zip

Your own `git push` is best, because the commits and the PR then show **your** name.
Only use this if you really cannot push. Make a zip with just the files you changed
(run this on your branch, **before** your branch is merged):

```
git archive --format=zip -o ArithmeticQuiz-V.zip HEAD $(git diff --name-only main...HEAD)
```

Send `ArithmeticQuiz-V.zip` to the owner. The folders inside it (`src/`, `test/`) match the
project, so the owner unzips it into their clone while on a branch named `feature/clear-scores`,
runs the tests, commits and pushes. (The commits will then carry the owner's name, which is why this is only a fallback.)

---
*Expected test result on your branch: `52 checks run, 0 failed.`.*
