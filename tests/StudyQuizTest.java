import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public final class StudyQuizTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudyQuiz quiz = new StudyQuiz();
            JButton next = button(quiz, "Next question");
            expect(!next.isEnabled(), "Next is disabled before answering");

            button(quiz, "3").doClick(0);
            expect(next.isEnabled(), "A response enables Next");
            expect(containsText(quiz, "Integer division drops"), "The first answer explains integer division");
            if (args.length == 1) snapshot(quiz, Path.of(args[0]));

            next.doClick(0);
            button(quiz, "first == second").doClick(0);
            expect(containsText(quiz, "first.equals(second)"), "A wrong answer identifies the expected choice");
            next.doClick(0);
            button(quiz, "3").doClick(0);
            next.doClick(0);
            button(quiz, "3 times").doClick(0);
            next.doClick(0);
            button(quiz, "Ends the method and can send a value back").doClick(0);
            button(quiz, "See results").doClick(0);
            expect(containsText(quiz, "You scored 4 out of 5."), "The result includes the final score");
            button(quiz, "Start over").doClick(0);
            expect(!button(quiz, "Next question").isEnabled(), "Starting over clears the old answer");
            expect(containsText(quiz, "7 / 2"), "Starting over shows the first question");
        });
        System.out.println("Quiz answer, explanation, scoring, and restart checks passed.");
    }

    private static JButton button(Container panel, String label) {
        JButton found = findButton(panel, label);
        if (found == null) throw new AssertionError("Missing button: " + label);
        return found;
    }

    private static JButton findButton(Container panel, String label) {
        for (Component child : panel.getComponents()) {
            if (child instanceof JButton button && label.equals(button.getText())) return button;
            if (child instanceof Container nested) {
                JButton found = findButton(nested, label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean containsText(Container panel, String fragment) {
        for (Component child : panel.getComponents()) {
            if (child instanceof JTextArea area && area.getText().contains(fragment)) return true;
            if (child instanceof Container nested && containsText(nested, fragment)) return true;
        }
        return false;
    }

    private static void expect(boolean success, String message) {
        if (!success) throw new AssertionError(message);
    }

    private static void snapshot(StudyQuiz quiz, Path path) {
        quiz.setSize(quiz.getPreferredSize());
        layout(quiz);
        BufferedImage image = new BufferedImage(quiz.getWidth(), quiz.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            quiz.printAll(graphics);
            Files.createDirectories(path.toAbsolutePath().getParent());
            ImageIO.write(image, "png", path.toFile());
        } catch (IOException error) {
            throw new IllegalStateException(error);
        } finally {
            graphics.dispose();
        }
    }

    private static void layout(Container panel) {
        panel.doLayout();
        for (Component child : panel.getComponents()) {
            if (child instanceof Container nested) layout(nested);
        }
    }
}
