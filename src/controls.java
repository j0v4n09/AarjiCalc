import javax.swing.*;
import java.awt.*;

/**
 * Bottom navigation bar: Previous, Reset, Next, and Finished.
 */
public class controls extends JPanel {
    //creating the instance variables necessary for the user to interact with the UI. 
    //This will allow the user to go back, forward in the problems. It will also allow them to reset their progress. 
    private final JButton prevButton;
    private final JButton resetButton;
    private final JButton nextButton;
    private final JButton finishedButton;

    public controls(home owner) {
        //creates a layout of the UI that splits it up into 5 regions so its easy to quickly know where to put things.
        setLayout(new BorderLayout());
        //this adds a slight border to the controls
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        //setBackground(new Color(240, 242, 245));
        setBackground(new Color(173,216,230));
        // ── button to move to the previous question ─────────────────────────────────────────────────────────
        prevButton = makeButton("Previous", new Color(70, 130, 180));
        prevButton.addActionListener(e -> owner.previousQuestion());

        // ── Main controls like resut ──────────────────────────────────────────────────
        resetButton = makeButton("Reset", new Color(120, 120, 120));
        resetButton.addActionListener(e -> owner.resetQuestion());

        // ── button to go to the next question ─────────────────────────────────────────────────────────
        nextButton = makeButton("Next", new Color(70, 130, 180));
        nextButton.addActionListener(e -> owner.nextQuestion());
        //this button is used to finish the questions and is like an "exit" button
        
        finishedButton = makeButton("Finished", new Color(56, 142, 60));
        finishedButton.addActionListener(e -> owner.finish());

        JButton generateBtn = makeButton("Generate", new Color(70, 100, 180));
        generateBtn.addActionListener(e -> owner.generateNewQuestion());
       
        //this creates a JPanel on the left side of the UI and uses the FlowLayout to align the different components of the panel to the left
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        leftPanel.setOpaque(false);
        //adds the "previous" button to the left panel
        leftPanel.add(prevButton);
        //this creates a JPanel for the center of the screen and uses Flow layout to center the components
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        
        JButton muteBtn = makeButton("Mute", new Color(100, 100, 100));
        muteBtn.addActionListener(e -> {
            if(owner.isMusicPlaying()) {
                owner.stopMusic();
                muteBtn.setText("Unmute");
            } else {
                owner.startMusic();
                muteBtn.setText("Mute");
            }
        });
        centerPanel.add(muteBtn);
        
        centerPanel.setOpaque(false);
        //this adds the reset button to the center of the screen
        centerPanel.add(resetButton);
        
        centerPanel.add(generateBtn);
        //this creates the right panel and uses the flow layout to align everything to the right
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        rightPanel.setOpaque(false);
        //this adds both the next button AND the finished button the right panel.
        rightPanel.add(nextButton);
        rightPanel.add(finishedButton);
        
        
        
        
        //this adds to the panels to the previous created regions
        add(leftPanel,   BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel,  BorderLayout.EAST);
    }

    
    public void updateButtons(int currentIndex, int total) {
        // enables the previous button only if the user isn't on the first question to prevent the code from going crazy
        prevButton.setEnabled(currentIndex > 0);
        //enables the next button to be used ONLY if hte the user isn't on the last question
        nextButton.setEnabled(currentIndex < total - 1);
        //this boolean checks if the total number of questions is more than zero
        boolean hasQuestions = total > 0;
        //only enables the reset and finished button if there are actually buttons to reset
        resetButton.setEnabled(hasQuestions);
        finishedButton.setEnabled(hasQuestions);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private JButton makeButton(String text, Color bg) {
        //this obviously creates the button
        JButton button = new JButton(text);
        //the rest of this is just some formatting stuff to make it readable and look okay
        button.setFont(new Font("Apple Chancery", Font.BOLD, 16));
        button.setBackground(bg);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        //i noticed that on my mac if i hover over something it turns into a hand so i learned how to do that myself!
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        //creates a size for the button
        button.setPreferredSize(new Dimension(130, 34));
        return button;
    }
}
