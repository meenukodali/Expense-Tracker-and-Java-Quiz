import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class QuizQuestionFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private ButtonGroup buttonGroup;
    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private JButton nextButton;

    private String userName;
    private int score;
    private int correctCount;
    private int questionIndex;
    private List<Question> questions;

    public QuizQuestionFrame(String name, int score, int correctCount, int questionIndex) {
        this.userName = name;
        this.score = score;
        this.correctCount = correctCount;
        this.questionIndex = questionIndex;

        initQuestions();
        initUI();
    }

    private void initQuestions() {
        questions = new ArrayList<>();
        questions.add(new Question("1. What is correct Syntax for main method of java class ?",
                new String[]{"public static int main(String [] args)", "public int main(String [] args)", "public static void main(String [] args)", "None of the Above"}, 2));
        questions.add(new Question("2. What is the size of int variable ?",
                new String[]{"8 Bit", "16 Bit", "32 Bit", "64 Bit"}, 2));
        questions.add(new Question("3. What is the default value of float variable ?",
                new String[]{"0.0d", "0.0f", "0", "Not Defined"}, 1));
        questions.add(new Question("4. Which of the Following is true about String ?",
                new String[]{"String is mutable", "String is immutable", "String is a data type", "None of the above"}, 1));
        questions.add(new Question("5. A Class always has a default constructor ?",
                new String[]{"True", "False"}, 1));
        questions.add(new Question("6. Which Operator is considered to be with highest precedence ?",
                new String[]{"() , []", "=", "?:", "%"}, 0));
        questions.add(new Question("7. What happens when thread's yeild() method is called ?",
                new String[]{"Thread returns to the ready state", "Thread returns to the waiting state", "Thread starts running", "None of the above"}, 0));
        questions.add(new Question("8. What is the extension of java code files ?",
                new String[]{".js", ".txt", ".class", ".java"}, 3));
        questions.add(new Question("9. Who invented java Programming ?",
                new String[]{"Guidd van Rossum", "James Gosling", "Dennis Ritchie", "Bjarne Stroustrup"}, 1));
        questions.add(new Question("10. Which component is used to compile debug and execute the java programs ?",
                new String[]{"JRE", "JIT", "JDK", "JVM"}, 2));
    }

    private void initUI() {
        if (questionIndex < 0 || questionIndex >= questions.size()) {
            questionIndex = 0;
        }

        Question q = questions.get(questionIndex);
        setTitle("Question " + (questionIndex + 1));
        setBackground(Color.WHITE);
        setBounds(100, 100, 450, 300);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(QuizQuestionFrame.this,
                        "Do you really want to exit the quiz? Progress will be lost.",
                        "Exit Quiz", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });

        questionLabel = new JLabel(q.getQuestionText());
        questionLabel.setFont(new Font("Times New Roman", Font.PLAIN, 15));
        questionLabel.setBounds(10, 31, 410, 24);
        contentPane.add(questionLabel);

        buttonGroup = new ButtonGroup();
        String[] opts = q.getOptions();
        optionButtons = new JRadioButton[opts.length];

        int yPos = 62;
        for (int i = 0; i < opts.length; i++) {
            optionButtons[i] = new JRadioButton(opts[i]);
            optionButtons[i].setBackground(Color.WHITE);
            optionButtons[i].setFont(new Font("Times New Roman", Font.PLAIN, 14));
            optionButtons[i].setBounds(20, yPos, 390, 23);
            buttonGroup.add(optionButtons[i]);
            contentPane.add(optionButtons[i]);
            yPos += 30;
        }

        String btnText = (questionIndex == questions.size() - 1) ? "Submit" : "Next";
        nextButton = new JButton(btnText);
        nextButton.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        nextButton.setBounds(320, 221, 89, 29);
        contentPane.add(nextButton);

        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = -1;
                for (int i = 0; i < optionButtons.length; i++) {
                    if (optionButtons[i].isSelected()) {
                        selectedIndex = i;
                        break;
                    }
                }

                if (selectedIndex == -1) {
                    JOptionPane.showMessageDialog(QuizQuestionFrame.this, "Please select an option.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (selectedIndex == q.getCorrectOptionIndex()) {
                    score += 5;
                    correctCount += 1;
                }

                dispose();
                if (questionIndex + 1 < questions.size()) {
                    QuizQuestionFrame nextFrame = new QuizQuestionFrame(userName, score, correctCount, questionIndex + 1);
                    nextFrame.setVisible(true);
                } else {
                    new resultPage(userName, score, correctCount);
                }
            }
        });
    }
}
