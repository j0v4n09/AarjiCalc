import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Centre panel that renders the current question and collects the student's answer.
 */
public class QuestionPanel extends JPanel {

    private final JLabel   questionNumberLabel;
    private final JLabel   difficultyType;
    private final JTextArea questionText;
    private final JTextArea answerField;
    private final JButton  checkButton;
    private final JLabel   resultLabel;
    JFrame home;
    
    private final JButton explainButton = new JButton("Show Explanation");
    
    public interface AnswerListener {
        void onAnswer(Question q, boolean correct);
    }
    private AnswerListener answerListener;
    public void setAnswerListener(AnswerListener l) { this.answerListener = l; }

    public QuestionPanel() {
        
        //this creates the 5 regions but adds a 10 pixel gap between the vertical and horizontal components
        setLayout(new BorderLayout(10, 10));
        //this improves readability by create an invisible border and providing consistent margins
        setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));
        setBackground(new Color(200, 255, 200));

        // This creates a header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        //creates the label for which question  you are on
        questionNumberLabel = new JLabel("Question 1 of 1");
        questionNumberLabel.setFont(new Font("Apple Chancery", Font.BOLD, 14));
        //this creates a label to tell the user what their difficulty is
        //btw i didn't know this at first but when you create a JLabel you have to put a placeholder like "Easy" that can be changed later
        difficultyType = new JLabel("Easy");
        difficultyType.setFont(new Font("Apple Chancery", Font.BOLD, 12));
        difficultyType.setOpaque(true);
        difficultyType.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        header.add(questionNumberLabel, BorderLayout.WEST);
        header.add(difficultyType,     BorderLayout.EAST);

        // This creates a textArea to actually display the question!
        questionText = new JTextArea();
        //this makes sure that the user can't edit the question
        questionText.setEditable(false);
        //it makes line wrapping automatic for better readability
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setFont(new Font("Apple Chancery", Font.PLAIN, 17));
        questionText.setBackground(getBackground());
        questionText.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        // This creates a panel for the user to actually input their answers
        JPanel answerSection = new JPanel(new BorderLayout(6, 6));
        answerSection.setOpaque(false);

        JLabel answerLabel = new JLabel("Your Answer:");
        answerLabel.setFont(new Font("Apple Chancery", Font.BOLD, 13));

        answerField = new JTextArea(3, 40);
        answerField.setFont(new Font("Apple Chancery", Font.PLAIN, 14));
        answerField.setLineWrap(true);
        answerField.setWrapStyleWord(true);
        answerField.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createLineBorder(new Color(180, 180, 180)), BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        
        //this creates the buttons ofr the user to check their answers
        checkButton = new JButton("Check");
        checkButton.setFont(new Font("Apple Chancery", Font.BOLD, 13));
        checkButton.setFocusPainted(false);
        checkButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        resultLabel = new JLabel(" ");
        resultLabel.setFont(new Font("Apple Chancery", Font.BOLD, 13));

        JPanel checkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        checkRow.setOpaque(false);
        checkRow.add(checkButton);
        checkRow.add(resultLabel);
  
        checkRow.add(explainButton);

        

        answerSection.add(answerLabel,                  BorderLayout.NORTH);
        answerSection.add(new JScrollPane(answerField), BorderLayout.CENTER);
        answerSection.add(checkRow,                     BorderLayout.SOUTH);

        add(header,        BorderLayout.NORTH);
        add(questionText,  BorderLayout.CENTER);
        add(answerSection, BorderLayout.SOUTH);
    }



    public void displayQuestion(Question q, int num, int total, AnswerListener listener) {
        this.answerListener = listener;
        questionNumberLabel.setText("Question " + num + " of " + total);
        //sets the difficulty type to the questions difficulty.
        difficultyType.setText(q.getDifficulty());
        difficultyType.setBackground(badgeColor(q.getDifficulty()));
        difficultyType.setForeground(Color.WHITE);

        questionText.setText(q.getProblem());
        resultLabel.setText(" ");

        // Replace previous check-answer listener so old questions don't bleed through
        
        for(ActionListener al : checkButton.getActionListeners())
        checkButton.removeActionListener(al);
        
        for(ActionListener al : explainButton.getActionListeners())
            explainButton.removeActionListener(al);
        explainButton.setVisible(q != null && q.hasBackend());
        checkButton.addActionListener(e -> checkAnswer(q));

        explainButton.setVisible(q != null && q.hasBackend());
        explainButton.addActionListener(e -> {
            if(q.hasBackend()) {
                JOptionPane.showMessageDialog(this,
                    q.getPracticeProblem().getExplanation(),
                    "Explanation",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });

    }

    public String getCurrentAnswer() {
        return answerField.getText();
    }

    public void setCurrentAnswer(String answer) {
        answerField.setText(answer);
        resultLabel.setText(" ");
    }

    public void clearAnswer() {
        answerField.setText("");
        resultLabel.setText(" ");
        answerField.requestFocus();
    }

    public void showNoQuestions() {
        //this is only used if there are no questions left.
        questionNumberLabel.setText("No questions available");
        difficultyType.setText("");
        difficultyType.setBackground(Color.LIGHT_GRAY);
        questionText.setText("No questions match the selected difficulty. Please choose a different level.");
        answerField.setText("");
        resultLabel.setText(" ");
    }
    
    private String normalize(String s) {
        return s.toLowerCase()
                .replace(" ", "")
                .replace("−", "-")
                .replace("*", "")
                .trim();
    }


    private void checkAnswer(Question q) {
        String given = answerField.getText().trim();
    
        if (given.isEmpty()) {
            resultLabel.setText("Enter an answer.");
            return;
        }
    
        boolean correct;
    
        if (q.hasBackend()) {
            try {
                MathFunction userAnswer =
                    new InputParser(
                        new Tokenizer(given).tokenize()
                    ).parse();
    
                correct = q.getPracticeProblem().checkAnswer(userAnswer);
    
            } catch (Exception e) {
                System.out.println("checkAnswer failed: " + e.getMessage());
                correct = false;
            }
        } else {
            correct = normalize(given).equals(normalize(q.getAnswer()));
        }
    
        if (correct) {
            resultLabel.setText("Correct!");
        } else {
            String answer = q.hasBackend()
                ? q.getPracticeProblem().getCorrectAnswer().toString()
                : q.getAnswer();
            resultLabel.setText("Incorrect. Answer: " + answer);
        }
    
        if(answerListener != null) {
            answerListener.onAnswer(q, correct);
        }
    }

    private Color badgeColor(String difficulty) {
        switch (difficulty) {
            case "Easy":   return new Color(56, 142, 60);
            case "Medium": return new Color(245, 124, 0);
            case "Hard":   return new Color(198, 40, 40);
            default:       return new Color(100, 100, 100);
        }
    }
}
