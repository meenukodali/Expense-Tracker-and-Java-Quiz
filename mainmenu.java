
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;



class mainmenu extends JFrame implements ActionListener {
    private JButton ExpenseTrackerButton;
    private JButton quizButton;

    public mainmenu() {
        setTitle("Main Menu");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        setLocationRelativeTo(null);

        ExpenseTrackerButton = new JButton("Expense Tracker");
        ExpenseTrackerButton.addActionListener(this);
        add(ExpenseTrackerButton);

        quizButton = new JButton("Java-Quiz");
        quizButton.addActionListener(this);
        add(quizButton);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == ExpenseTrackerButton) {
            new ExpenseTracker();
        } else if (e.getSource() == quizButton) {
            mainPage window = new mainPage();
            window.frmQuizApplicationLogin.setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new mainmenu().setVisible(true);
            }
        });
    }
}