import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.*;
import java.net.URL;





/**
 * Root window that wires together the three panels and owns the question bank.
 */
public class home extends JFrame {

    private final List<Question> allQuestions    = new ArrayList<>();
    private final List<Question> questionSequence = new ArrayList<>();
    private final List<Question> unseenQuestions  = new ArrayList<>();
    private int currentIndex = -1;

    // Tracks right/wrong per topic for weighted question selection
    private final PerformanceTracker tracker = new PerformanceTracker();

    // Record the students answers
    private final Map<Question, String> savedAnswers = new HashMap<>();

    private final difficulty    difficultyPanel;
    private final QuestionPanel questionPanel;
    private final controls      controlPanel;

    private final CardLayout cardLayout    = new CardLayout();
    private final JPanel     cardContainer = new JPanel(cardLayout);

    // Score tracking
    private int correctAnswers = 0;
    private int totalAnswered  = 0;
    private JLabel scoreLabel;
    
    private Clip backgroundMusic;
    
    JFrame home;

    public home(JFrame launcher) {
        super("Calculus Practice");
        
        this.home = launcher;
        
        JButton backBtn = new JButton("Back");

        backBtn.addActionListener(e -> {
            home.setVisible(true);
            stopMusic();
            CalcRunner.backgroundMusic.setFramePosition(0);
            CalcRunner.backgroundMusic.start();
            dispose();
        });
        
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 600);
        setMinimumSize(new Dimension(600, 650));
        setLocationRelativeTo(null);

        buildQuestionBank();
        unseenQuestions.addAll(allQuestions);

        // Score label
        scoreLabel = new JLabel("Score: 0 / 0  (0%)", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Apple Chancery", Font.BOLD, 16));
        scoreLabel.setForeground(new Color(40, 80, 40));

        // Title row: logo on the left, "AarjiCalc" in the center
        JLabel titleText = new JLabel("AarjiCalc", SwingConstants.CENTER);
        titleText.setFont(new Font("Apple Chancery", Font.BOLD, 35));

        JLabel titleIcon = new JLabel();
        ImageIcon smallLogo = loadLogo(120, 120);
        if (smallLogo != null) titleIcon.setIcon(smallLogo);
        titleIcon.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 8));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(255, 250, 150));
        titlePanel.add(titleIcon, BorderLayout.WEST);
        titlePanel.add(titleText, BorderLayout.CENTER);

        // Panels 
        difficultyPanel = new difficulty(this);
        questionPanel   = new QuestionPanel();
        controlPanel    = new controls(this);

        // Top section:
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(255, 250, 150));
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(scoreLabel, BorderLayout.CENTER);
        topPanel.add(difficultyPanel, BorderLayout.SOUTH);
        topPanel.add(backBtn, BorderLayout.NORTH);

        // Main card
        
        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.add(topPanel, BorderLayout.NORTH);
        mainCard.add(questionPanel, BorderLayout.CENTER);
        mainCard.add(controlPanel, BorderLayout.SOUTH);

        // Card container: welcome
        cardContainer.add(new welcome(this), "welcome");
        cardContainer.add(mainCard, "main");
        cardLayout.show(cardContainer, "welcome");

        setLayout(new BorderLayout());
        add(cardContainer, BorderLayout.CENTER);

        advanceFromPool();
    }

    // Card switching
    
    public void showMainContent() {
        cardLayout.show(cardContainer, "main");
        startMusic();
    }

    // Adaptive question pool

    /**
     * Picks the next question from the unseen pool using PerformanceTracker's
     * weighted-random selection, adds it to the history, and displays it.
     */
    private void advanceFromPool() {
        Question next = tracker.pickNext(unseenQuestions);
        if (next == null) return;
        unseenQuestions.remove(next);
        questionSequence.add(next);
        currentIndex = questionSequence.size() - 1;
        showQuestion(currentIndex);
    }

    private void showQuestion(int index) {
        Question q = questionSequence.get(index);
        int total  = questionSequence.size() + unseenQuestions.size();

        // callback updates tracker AND score label when student checks an answer
        questionPanel.displayQuestion(q, index + 1, total, (question, correct) -> {
            tracker.record(question.getTopic(), correct);
            totalAnswered++;
            if (correct) correctAnswers++;
            int pct = totalAnswered == 0 ? 0 : correctAnswers * 100 / totalAnswered;
            scoreLabel.setText("Score: " + correctAnswers + " / " + totalAnswered
                               + "  (" + pct + "%)");
        });

        questionPanel.setCurrentAnswer(savedAnswers.getOrDefault(q, ""));
        controlPanel.updateButtons(index, total);
    }

    private void saveCurrentAnswer() {
        if (currentIndex >= 0 && currentIndex < questionSequence.size()) {
            savedAnswers.put(questionSequence.get(currentIndex),
                             questionPanel.getCurrentAnswer());
        }
    }

    // Navigation

    public void nextQuestion() {
        saveCurrentAnswer();
        if (currentIndex < questionSequence.size() - 1) {
            currentIndex++;
            showQuestion(currentIndex);
        } else {
            advanceFromPool();
        }
    }

    public void previousQuestion() {
        if (currentIndex > 0) {
            saveCurrentAnswer();
            currentIndex--;
            showQuestion(currentIndex);
        }
    }

    public void resetQuestion() {
        if (currentIndex >= 0 && currentIndex < questionSequence.size()) {
            savedAnswers.remove(questionSequence.get(currentIndex));
            questionPanel.clearAnswer();
        }
    }

    public void finish() {
        int total    = questionSequence.size() + unseenQuestions.size();
        int answered = 0;
        for (Question q : questionSequence) {
            String ans = savedAnswers.get(q);
            if (ans != null && !ans.trim().isEmpty()) answered++;
        }
        JOptionPane.showMessageDialog(this,
            "Session complete!\n\n"
            + "Questions answered : " + answered + " / " + total + "\n"
            + "Questions skipped  : " + (total - answered) + "\n"
            + "Final score        : " + correctAnswers + " / " + totalAnswered,
            "Finished", JOptionPane.INFORMATION_MESSAGE);
    }

    // Difficulty filter
    public void filterByDifficulty(String level) {
        saveCurrentAnswer();
        unseenQuestions.clear();
        questionSequence.clear();
        currentIndex = -1;
        for (Question q : allQuestions) {
            if (level.equals("All") || q.getDifficulty().equals(level))
                unseenQuestions.add(q);
        }
        if (unseenQuestions.isEmpty()) {
            questionPanel.showNoQuestions();
            controlPanel.updateButtons(-1, 0);
        } else {
            advanceFromPool();
        }
    }

    // Generate new question on demand

    public void generateNewQuestion() {
        PracticeProblem p = ProblemGenerator.generate(5 + Math.random() * 5);
        Question q = new Question(p);
        allQuestions.add(q);
        unseenQuestions.add(q);
        advanceFromPool();
    }

    // Question bank

    private void buildQuestionBank() {
        // Easy – Derivatives
        allQuestions.add(new Question(
                "Find the derivative of f(x) = x² *enter just the expression",
                "2x", "Easy", "Derivatives"));
        allQuestions.add(new Question(
                "Find the derivative of f(x) = 3x + 5",
                "3", "Easy", "Derivatives"));
        allQuestions.add(new Question(
                "Find the derivative of f(x) = 7",
                "0", "Easy", "Derivatives"));

        // Easy – Integrals
        allQuestions.add(new Question(
                "Evaluate:  ∫ 2x dx  *use C for the constant  *use ^ for powers",
                "x^2 + C", "Easy", "Integrals"));

        // Medium - Derivatives
        allQuestions.add(new Question(
                "Find the derivative of f(x) = x^3 - 4x^2 + 7",
                "3x^2 - 8x", "Medium", "Derivatives"));
        allQuestions.add(new Question(
                "Find the derivative of f(x) = sin(x) * cos(x)  (product rule)",
                "cos(x)^2 - sin(x)^2", "Medium", "Derivatives"));
        allQuestions.add(new Question(
                "Find the derivative of f(x) = e^x * x",
                "e^x(x+1)", "Medium", "Derivatives"));

        // Medium – Integrals
        allQuestions.add(new Question(
                "Evaluate:  ∫ (3x^2 + 2x) dx  *use C for the constant",
                "x^3 + x^2 + C", "Medium", "Integrals"));

        // Hard – Derivatives
        allQuestions.add(new Question(
                "Find the derivative of f(x) = ln(x^2 + 1)",
                "2x/(x^2+1)", "Hard", "Derivatives"));
        allQuestions.add(new Question(
                "Find the second derivative of f(x) = x^4 - 3x^2",
                "12x^2 - 6", "Hard", "Derivatives"));

        // Hard – Integrals
        allQuestions.add(new Question(
                "Evaluate:  ∫ x * e^x dx  (integration by parts)",
                "e^x(x-1) + C", "Hard", "Integrals"));

        // Hard – Limits
        allQuestions.add(new Question(
                "Evaluate the limit:  lim(x→0) sin(x) / x",
                "1", "Hard", "Limits"));

        // Generated backend questions across difficulty range
        for (int d = 1; d <= 10; d++) {
            allQuestions.add(new Question(ProblemGenerator.generate(d)));
        }
    }

    // Helpers
    /**
     * Loads logo.png from the project folder and scales it to the given size.
     * Returns null silently if the file hasn't been added yet.
     */
    private ImageIcon loadLogo(int width, int height) {
        URL resource = getClass().getResource("logo.png");
        if (resource == null) return null;
        Image scaled = new ImageIcon(resource).getImage()
                           .getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
    
    public void startMusic() {
        try {
            URL url = getClass().getResource("WiiTheme.wav");
            if(url == null) return; // no file, skip
            AudioInputStream audio = AudioSystem.getAudioInputStream(url);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audio);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY); // loops forever
            backgroundMusic.start();
        } catch(Exception e) {
            System.out.println("Music failed: " + e.getMessage());
        }
    }
    
    public void stopMusic() {
        if(backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }
    
    public boolean isMusicPlaying() {
        return backgroundMusic != null && backgroundMusic.isRunning();
    }
}