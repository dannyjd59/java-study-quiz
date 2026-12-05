import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public final class StudyQuiz extends JPanel {
    private static final Color INK = new Color(27, 36, 49);
    private static final Color MUTED = new Color(70, 86, 103);
    private static final Color BACKGROUND = new Color(236, 242, 240);
    private static final Color ACCENT = new Color(22, 98, 76);

    private record Question(String topic, String prompt, List<String> choices,
                            int answer, String explanation) {}

    private static final List<Question> QUESTIONS = List.of(
        new Question("Numbers", "What is the result of 7 / 2 when both operands are ints?",
            List.of("3", "3.5", "4", "The code will not compile"), 0,
            "Integer division drops the fractional part. Use 7 / 2.0 to get 3.5."),
        new Question("Strings", "Which expression checks whether two strings have the same text?",
            List.of("first == second", "first.equals(second)", "first = second", "first != second"), 1,
            "equals compares the contents of strings. == checks whether both variables refer to the same object."),
        new Question("Arrays", "What is the last valid index of an array with four elements?",
            List.of("4", "1", "3", "5"), 2,
            "Indexes start at zero, so the last valid index is length minus one."),
        new Question("Loops", "How many times does this loop execute? for (int i = 1; i < 4; i++)",
            List.of("2 times", "4 times", "0 times", "3 times"), 3,
            "The loop runs with i equal to 1, 2, and 3. The condition fails when i reaches 4."),
        new Question("Methods", "What does the return statement do inside a method?",
            List.of("Ends the method and can send a value back", "Restarts the method",
                    "Prints a value to the console", "Creates a new variable"), 0,
            "return ends the current method. A method with a non-void return type must return a value.")
    );

    private final JLabel counter = new JLabel();
    private final JProgressBar progress = new JProgressBar(0, QUESTIONS.size());
    private final JLabel topic = new JLabel();
    private final JTextArea prompt = textArea();
    private final JTextArea feedback = textArea();
    private final JButton[] choices = new JButton[4];
    private final JButton advance = new JButton("Next question");
    private int index;
    private int score;
    private boolean answered;
    private boolean finished;

    StudyQuiz() {
        super(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        setPreferredSize(new Dimension(660, 530));

        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel title = new JLabel("Java Study Quiz");
        title.setForeground(INK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        header.add(title, BorderLayout.NORTH);
        counter.setForeground(MUTED);
        header.add(counter, BorderLayout.CENTER);
        progress.setForeground(ACCENT);
        progress.getAccessibleContext().setAccessibleName("Questions answered");
        header.add(progress, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel question = new JPanel(new BorderLayout(0, 8));
        question.setOpaque(false);
        topic.setForeground(ACCENT);
        topic.setFont(topic.getFont().deriveFont(Font.BOLD, 14f));
        question.add(topic, BorderLayout.NORTH);
        prompt.setFont(prompt.getFont().deriveFont(Font.BOLD, 18f));
        prompt.setRows(2);
        question.add(prompt, BorderLayout.CENTER);
        card.add(question, BorderLayout.NORTH);

        JPanel options = new JPanel(new GridLayout(4, 1, 0, 8));
        options.setOpaque(false);
        for (int i = 0; i < choices.length; i++) {
            int choice = i;
            choices[i] = new JButton();
            choices[i].setHorizontalAlignment(JButton.LEADING);
            choices[i].addActionListener(event -> answer(choice));
            options.add(choices[i]);
        }
        card.add(options, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        feedback.setForeground(MUTED);
        feedback.setRows(3);
        feedback.getAccessibleContext().setAccessibleName("Answer explanation");
        footer.add(feedback, BorderLayout.CENTER);
        advance.addActionListener(event -> next());
        footer.add(advance, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        showQuestion();
    }

    private static JTextArea textArea() {
        JTextArea field = new JTextArea();
        field.setEditable(false);
        field.setLineWrap(true);
        field.setWrapStyleWord(true);
        field.setOpaque(false);
        field.setForeground(INK);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        return field;
    }

    private void showQuestion() {
        answered = false;
        Question question = QUESTIONS.get(index);
        counter.setText("Question " + (index + 1) + " of " + QUESTIONS.size()
                        + "    |    Score: " + score);
        progress.setValue(index);
        topic.setText(question.topic());
        prompt.setText(question.prompt());
        for (int i = 0; i < choices.length; i++) {
            choices[i].setText(question.choices().get(i));
            choices[i].setEnabled(true);
        }
        feedback.setText("Choose an answer to see an explanation.");
        advance.setText(index + 1 == QUESTIONS.size() ? "See results" : "Next question");
        advance.setEnabled(false);
    }

    private void answer(int choice) {
        if (answered || finished) return;
        answered = true;
        Question question = QUESTIONS.get(index);
        boolean correct = choice == question.answer();
        if (correct) score++;
        for (JButton button : choices) button.setEnabled(false);
        String result = correct ? "Correct. " : "Answer: " + question.choices().get(question.answer()) + ". ";
        feedback.setText(result + question.explanation());
        counter.setText("Question " + (index + 1) + " of " + QUESTIONS.size()
                        + "    |    Score: " + score);
        progress.setValue(index + 1);
        advance.setEnabled(true);
        advance.requestFocusInWindow();
    }

    private void next() {
        if (finished) {
            index = 0;
            score = 0;
            finished = false;
            showQuestion();
        } else if (answered && index + 1 < QUESTIONS.size()) {
            index++;
            showQuestion();
        } else if (answered) {
            finished = true;
            topic.setText("Results");
            prompt.setText("You scored " + score + " out of " + QUESTIONS.size() + ".");
            for (JButton button : choices) button.setText("");
            feedback.setText("Try another round and see which concepts stick.");
            advance.setText("Start over");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Java Study Quiz");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new StudyQuiz());
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }
}
