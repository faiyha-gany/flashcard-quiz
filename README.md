# Flashcard Quiz

A small Java console app for learning with your own flashcards: for exams, vocabulary, or anything else you want to memorize.

I built it during my first semester of Business Information Systems (IMBIT) at DHBW Stuttgart to practice Java and to have a tool I actually use for exam prep.

## Features

- **Your own decks:** each deck is a simple `.csv` file in the `decks` folder
- **Two learning modes:**
  - *Type mode*: type the answer and the app checks it (ignores upper/lower case and extra spaces)
  - *Flip mode*: think of the answer, flip the card, rate yourself (better for longer answers)
- **Review rounds:** cards you got wrong come back until you know them
- **Progress tracking:** every finished quiz is saved to `results.csv`, and your last 5 results per deck are shown

## Example

```
[3/12] Which loop runs at least once?
Your answer: do-while
Correct!

[4/12] Which keyword is used to inherit from a class?
Your answer: implements
Not quite. Correct answer: extends
...
Result: 10/12 correct on the first try.
Your last results for "java-basics":
  2026-12-18 15:07   8/12 (67%)
  2026-12-19 10:30   10/12 (83%)
```

## How to run

You need Java 17 or newer. From the project folder:

```bash
javac -d out src/*.java
java -cp out Main
```

Type `q` during a quiz to stop.

## Create your own deck

Create a new file in `decks/`, e.g. `decks/my-exam.csv`:

```
# Lines starting with # are comments
Question;Answer
What does CPU stand for?;Central Processing Unit
```

One card per line, question and answer separated by a semicolon `;`.

## Project structure

| File | What it does |
|---|---|
| `Main.java` | Menu: choose a deck and mode, show the result |
| `Deck.java` | Loads cards from a CSV file and shuffles them |
| `Flashcard.java` | One card; checks typed answers |
| `QuizSession.java` | Runs a quiz round and the review rounds |
| `ResultLog.java` | Saves and shows your results |

## What I learned

- Splitting a program into classes with clear responsibilities
- Reading and writing files with `java.nio.file`
- Working with lists, enums and user input
- Handling wrong input without the program crashing

## Ideas for next steps

- [ ] Spaced repetition (show hard cards more often)
- [ ] Multiple-choice mode
- [ ] Graphical interface (JavaFX)
- [ ] Unit tests with JUnit
