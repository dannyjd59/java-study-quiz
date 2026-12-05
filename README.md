# Java Study Quiz

A small desktop quiz for reviewing Java fundamentals. It walks through five questions on integer division, strings, arrays, loops, and methods. Every answer comes with an explanation, and you can start another round from the score screen.

![Java Study Quiz showing an explanation after answering the first question](quiz.png)

## Run it locally

You’ll need **JDK 17 or newer**. The project uses Swing from the Java standard library and has no external dependencies.

```sh
javac -d out src/StudyQuiz.java
java -cp out StudyQuiz
```

## Code walkthrough

- The `Question` record keeps each prompt, its choices, the correct answer, and the explanation together.
- `answer` scores the question once, then unlocks the Next button. `next` advances the quiz or starts a new round.
- Swing buttons link to those methods through action listeners. The interface starts on Swing’s event dispatch thread.

To practice extending the app, add a question to `QUESTIONS`, check its answer and explanation, then rerun the quiz. The correct answer uses a zero-based index.

## Run the checks

```sh
javac --release 17 -d out src/StudyQuiz.java tests/StudyQuizTest.java
java -Djava.awt.headless=true -cp out StudyQuizTest
```

For more guided practice, visit [CodeQuest](https://codequests.org/).
