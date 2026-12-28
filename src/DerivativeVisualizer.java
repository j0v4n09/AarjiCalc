// import java graphics
// awt is abstract window toolkit
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.sound.sampled.*;

public class DerivativeVisualizer extends JFrame {
    // private instance variables
    
    /** 
     * Private Instance Field:
     * A variable for the currently selected function
     * A Variable for the x-cordinate of the first point (used for tan and secant lines)
     * A Variable for the x-coordinate of the 2nd point (only the sec line)
     * A Variable for to determine if the secant line should be drawn
     * A Variable for the JPanel that handles the drawing of the grid, curve, and line
     * A Variable for to adjust the x-coordinate of the first point interactively
     * A Variable for the current x value of the first point
     * A Variable for the calculated slopes of tan and sec lines
     * A Variable for the main application window to allow returning to the home page
     * A Variable for displaying error messages such as domain or invalid inputs, helpful for user and debugging
     * A Variable for the current mathematic function being visualized
     * A Variable for the audio clip used for the background music
    */
    private String selectedFunc = "Sine";
    private double point1x = 0.0; // first and second point
    private double point2x = 2.0;
    private boolean showTangent = false;
    private boolean showSecant = false; 
    private GraphPanel graph;
    private JSlider p1Slider;
    private JLabel p1Label;
    private JLabel slopeLabel;
    private JFrame home;
    private JLabel errorLabel = new JLabel("");
    private MathFunction currentFunction = new TrigFunction(Trig.SIN, Mode.RADIAN); 
    private Clip backgroundMusic;
    
    /**
     * Constructs a new DerivativeVisualizer window and initalizes all GUI components.
     * @param launcher The main home screen {@link JFrame} that launched this visualizer.
     * This is used by the back button to return to the home screen.
     */
    public DerivativeVisualizer(JFrame launcher) {
        startMusic();
        this.home = launcher;
        setTitle("Derivative and Secant Line Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLayout(new BorderLayout());
    
        graph = new GraphPanel();
        add(graph, BorderLayout.CENTER);
    
        // main control panel using BoxLayout — stacks vertically
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        controlPanel.setBackground(new Color(240, 240, 240));
    
        // ── Row 1: function buttons ──────────────────────────────────────────
        JPanel funcRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        funcRow.setBackground(new Color(240, 240, 240));
        funcRow.add(new JLabel("Function:"));
    
        String[] funcs = {"Sine", "Cosine", "Tangent", "Exponential", "Logarithmic"};
        MathFunction[] mFuncs = {
            new TrigFunction(Trig.SIN, Mode.RADIAN),
            new TrigFunction(Trig.COS, Mode.RADIAN),
            new TrigFunction(Trig.TAN, Mode.RADIAN),
            new ExponentialFunction(Math.E, 1.0),
            new LogFunction(Math.E, 1.0)
        };
        for(int j = 0; j < funcs.length; j++) {
            final MathFunction mf = mFuncs[j];
            JButton btn = new JButton(funcs[j]);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            btn.addActionListener(e -> {
                currentFunction = mf;
                graph.repaint();
                updateSlopes();
            });
            funcRow.add(btn);
        }
    
        // ── Row 2: checkboxes ────────────────────────────────────────────────
        JPanel checkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 2));
        checkRow.setBackground(new Color(240, 240, 240));
    
        JCheckBox tangentCheck = new JCheckBox("Show Tangent Line");
        tangentCheck.addActionListener(e -> {
            showTangent = tangentCheck.isSelected();
            graph.repaint();
        });
    
        JCheckBox secantCheck = new JCheckBox("Show Secant Line");
        secantCheck.addActionListener(e -> {
            showSecant = secantCheck.isSelected();
            graph.repaint();
        });
    
        checkRow.add(tangentCheck);
        checkRow.add(secantCheck);
    
        // ── Row 3: Point 1 slider ────────────────────────────────────────────
        
        JPanel p1Row = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        p1Row.setBackground(new Color(240, 240, 240));
        p1Row.add(new JLabel("Point 1 (x):"));
        p1Slider = new JSlider(-100, 100, 0);
        p1Slider.setPreferredSize(new Dimension(300, 30));
        p1Label = new JLabel("0.0");
        p1Slider.addChangeListener(e -> {
            point1x = p1Slider.getValue() / 10.0;
            p1Label.setText(String.format("%.1f", point1x));
            updateSlopes();
            graph.repaint();
        });
        p1Row.add(p1Slider);
        p1Row.add(p1Label);
    
        // ── Row 4: Point 2 slider ────────────────────────────────────────────
        JPanel p2Row = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        p2Row.setBackground(new Color(240, 240, 240));
        p2Row.add(new JLabel("Point 2 (x):"));
        JSlider p2Slider = new JSlider(-100, 100, 20);
        p2Slider.setPreferredSize(new Dimension(300, 30));
        JLabel p2Label = new JLabel("2.0");
        p2Slider.addChangeListener(e -> {
            point2x = p2Slider.getValue() / 10.0;
            p2Label.setText(String.format("%.1f", point2x));
            updateSlopes();
            graph.repaint();
        });
        p2Row.add(p2Slider);
        p2Row.add(p2Label);
    
        // ── Row 5: slope display ─────────────────────────────────────────────
        JPanel slopeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        slopeRow.setBackground(new Color(240, 240, 240));
        slopeLabel = new JLabel("Tangent Slope: 0.0  |  Secant Slope: 0.0");
        slopeLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        slopeRow.add(slopeLabel);
    
        // ── Row 6: custom input ──────────────────────────────────────────────
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        inputRow.setBackground(new Color(240, 240, 240));
        JTextField funcField = new JTextField(15);
        JButton graphBtn = new JButton("Graph");
        errorLabel.setForeground(Color.RED);
        graphBtn.addActionListener(e -> {
            try {
                String text = funcField.getText().trim();
                if(text.isEmpty()) return;
                currentFunction = new InputParser(
                    new Tokenizer(text).tokenize()).parse();
                errorLabel.setText("");
                graph.repaint();
                updateSlopes();
            } catch(DomainError ex) {
                errorLabel.setText("Error: " + ex.getMessage());
            } catch(Exception ex) {
                errorLabel.setText("Invalid expression");
            }
        });
        inputRow.add(new JLabel("f(x) = "));
        inputRow.add(funcField);
        inputRow.add(graphBtn);
        inputRow.add(errorLabel);
    
        // ── Row 7: back button ───────────────────────────────────────────────
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        backRow.setBackground(new Color(240, 240, 240));
        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> {
            home.setVisible(true);
            stopMusic();
            CalcRunner.backgroundMusic.setFramePosition(0);
            CalcRunner.backgroundMusic.start();
            dispose();
        });
        backRow.add(backBtn);
    
        // add all rows
        controlPanel.add(funcRow);
        controlPanel.add(checkRow);
        controlPanel.add(p1Row);
        controlPanel.add(p2Row);
        controlPanel.add(slopeRow);
        controlPanel.add(inputRow);
        controlPanel.add(backRow);
    
        add(controlPanel, BorderLayout.SOUTH);
        updateSlopes();
    }
    
    /**
     * Initializes and starts the background music.
     * Searches for the specific Tears of the Kingdom.wav file in the project folder.
     * If it is found, an AudioInputStream is opened and the clip loops continuously
     */
    public void startMusic() {
        try {
            URL url = getClass().getResource("Korok Forest (Day) - Tears of the Kingdom OST.wav.wav");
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
    
    /**
     * If background music is currently playing, then it is stopped.
     */
    public void stopMusic() {
        if(backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }
    
    /**
     * Calculates and updates the UI labels with the current tan and sec slopes.
     * Ituses the derivates for the tangent slope and the difference quotient
     * for the secant line. If the two points are extremely close, it 
     * substitutes the secant slope with the tangent slope to prevent
     * division by zero errors.
     */
    public void updateSlopes() {
        try {
            double y1 = currentFunction.evaluate(point1x);
            double y2 = currentFunction.evaluate(point2x);
            
            double mTan = graph.getDerivative(point1x);
            double mSec = (Math.abs(point2x - point1x) < 0.001) ? 
                           mTan : (y2 - y1) / (point2x - point1x);
            
            // also show symbolic derivative
            MathFunction deriv = currentFunction.getDerivative();
            String derivStr = (deriv != null) ? "  f'(x) = " + deriv.toString() : "";
            
            slopeLabel.setText(String.format(
                "Tangent Slope: %.3f  |  Secant Slope: %.3f%s", 
                mTan, mSec, derivStr));
        } catch(Exception e) {
            slopeLabel.setText("Cannot compute at this point");
        }
    }
    
    /**
     * Graph Panel is a custom JPanel responsible for rendering the 
     * coordinate frid, the function's curves, points, and tangent/secant lines.
     */
    public class GraphPanel extends JPanel {
        /**
         * Private instance field:
         * A Variable for the minimum and maximum x values for the grid
         * A Variable for the minimum and maximum y values for the grid
         * A Variable for the state to track if the user is dragging point 1 with the mous
         */
        private final double MIN_X = -10.0;
        private final double MAX_X = 10.0;
        private final double MIN_Y = -10.0;
        private final double MAX_Y = 10.0;
        private boolean isDraggingP1 = false;
        
        /**
         * Constructs a new GraphPanel, sets the background to white,
         * and registers mouse listeners to allow interactive dragging
         * of point 1.
         */
        public GraphPanel() {
            setBackground(Color.WHITE);
            
            addMouseListener(new MouseAdapter() {
                /**
                 * Checks to see if the mouse is pressed within 15px of the point from
                 * positive and negative directions. Set isDraggingP1 to true if the mouse
                 * is + or - 15px of the point 1.
                 */
                @Override
                public void mousePressed(MouseEvent e) {
                    int p1ScreenX = getScreenX(point1x);
                    int p1ScreenY = getScreenY(evaluate(point1x));
                    
                    // checks if the point + or - 15px is being clicked, if so, move point
                    if (Math.abs(e.getX() - p1ScreenX) < 15 && Math.abs(e.getY() - p1ScreenY) < 15) {
                        isDraggingP1 = true;
                    }
                }
                
                /**
                 * when the mouse is released, set dragging to false
                 */
                @Override
                public void mouseReleased(MouseEvent e) {
                    isDraggingP1 = false;
                }
            });
            
            addMouseMotionListener(new MouseAdapter() {
                /**
                 * if the point is being dragged, change the x value and y value.
                 * Make sure it is still in the bounds of the graph
                 * Set the p1Slider to the new x value
                 */
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (isDraggingP1) {
                        double mathX = MIN_X + ((double) e.getX() / getWidth()) * (MAX_X - MIN_X);
                        if (mathX < MIN_X) {
                            mathX = MIN_X;
                        }
                        if (mathX > MAX_X) {
                            mathX = MAX_X;
                        }
                        
                        p1Slider.setValue((int) Math.round(mathX * 10));
                    }
                }
            });
        }
        
        /**
         * Evaluates the current mathematical function at a given x-value.
         * @param x The input x value
         * @return The corresponding y-value, or {@code Double.NaN} if a domain error occurs. 
         */
        private double evaluate(double x) {
            try {
                return currentFunction.evaluate(x);
            } catch(MathError e) {
                return Double.NaN;
            }
        }
        
        // calc slop at any point
        /**
         * Calculates the slope of the tangent line (the derivative) at a given point.
         * It attempts to calculate the exact symbolic derivative for the max accuracy.
         * If the symbolic derivative is unavailable or fails, it falls back to a 
         * numerical derivative calculation. 
         */
        private double getDerivative(double x) {
            try {
                // try symbolic first, more accurate
                MathFunction deriv = currentFunction.getDerivative();
                if(deriv != null) return deriv.evaluate(x);
            } catch(Exception e) {
                // fall through to numerical
            }
            // numerical fallback
       
            return currentFunction.numericalDerivative(x);
        }
        
        /**
         * Converts the mat x-coordinate into a graphical screen x-ccordinate, in pixels.
         * This is done by calculating how far along the the math x value is on the x axis
         * as a percentage then scaling that percentage to the pixel width of the panel.
         * @param mathX The theoretical x coordinate from the math model
         * @retun The corresponding x-coordinate in pixels for screen recording.
         */
        private int getScreenX(double mathX) {
            return (int) ((mathX - MIN_X) / (MAX_X - MIN_X) * getWidth());
        }
        
        /**
         * Converts the math y coordinate into its graphical screen y coordinate, pixels.
         * Calculates the percentage along the math y-axis, scales it to pixels then
         * subtracts total height to inverse. This is because drawing starts at the top left corner 
         * of objects.
         * @param mathY The theoretical y-coordinate from the math model.
         * @retun The corresponding y pixel coordinate for screen rendering
         */
        private int getScreenY(double mathY) {
            return (int) (getHeight() - (mathY - MIN_Y) / (MAX_Y - MIN_Y) * getHeight());
        }
        
        /**
         * Overrides the default JPanel behavior to draw the aces, grid, curve, and points.
         * Also the secant and tangent lines.
         * @param g The Graphics context used for drawing.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(230, 230, 230));
            
            // grid
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int i = (int) MIN_X; i <= (int) MAX_X; i++) {
                // vertical
                g2d.setColor(new Color(230, 230, 230));
                int screenX = getScreenX(i);
                g2d.drawLine(screenX, 0, screenX, getHeight());
                
                // x-axis nums
                g2d.setColor(Color.GRAY);
                if (i != 0) {
                    g2d.drawString(String.valueOf(i), screenX + 3, getScreenY(0) + 12);
                }
                
                //horizontal
                g2d.setColor(new Color(230, 230, 230));
                int screenY = getScreenY(i);
                g2d.drawLine(0, screenY, getWidth(), screenY);
                
                // y-axis nums
                g2d.setColor(Color.GRAY);
                if (i != 0) {
                    g2d.drawString(String.valueOf(i), getScreenX(0) + 3, screenY - 3);
                }
            }
            
            // axes
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(0, getScreenY(0), getWidth(), getScreenY(0));
            g2d.drawLine(getScreenX(0), 0, getScreenX(0), getHeight());
            
            // func curve
            
            int prevX = 0;
            int prevY = getScreenY(evaluate(MIN_X));
            
            double[][] data = FunctionGrapher.sample(currentFunction, MIN_X, MAX_X, getWidth());
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2));
            for(int i = 0; i<data[0].length - 1; i++)
            {
                double y1val = data[1][i];
                double y2val = data[1][i+1];
                if(!Double.isNaN(y1val) && !Double.isNaN(y2val) &&
                   y1val > MIN_Y*2 && y1val < MAX_Y*2 &&
                   y2val > MIN_Y*2 && y2val < MAX_Y*2) {
                    g2d.drawLine(
                        getScreenX(data[0][i]),   getScreenY(y1val),
                        getScreenX(data[0][i+1]), getScreenY(y2val)
                    );
                }   
            }
            
            
            // vars used for plotting and graphing tan/sec lines
            double y1 = evaluate(point1x);
            double y2 = evaluate(point2x);
            int p1ScreenX = getScreenX(point1x);
            int p1ScreenY = getScreenY(y1);
            int p2ScreenX = getScreenX(point2x);
            int p2ScreenY = getScreenY(y2);
            
            // tangent line
            if (showTangent) {
                double slope = getDerivative(point1x);
                
                double leftY = slope * (MIN_X - point1x) +y1; 
                double rightY = slope * (MAX_X - point1x) + y1;
                
                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(getScreenX(MIN_X), getScreenY(leftY), getScreenX(MAX_X), getScreenY(rightY));
            }
            
            // sec line
            if (showSecant) {
                // might rewrite to be proper if statement
                double slope = Math.abs(point2x - point1x) < 0.001 ? getDerivative(point1x) : (y2-y1) / (point2x - point1x);
                double leftY = slope * (MIN_X - point1x) + y1;
                double rightY = slope * (MAX_X - point1x) + y1;
                
                g2d.setColor(Color.GREEN);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(getScreenX(MIN_X), getScreenY(leftY), getScreenX(MAX_X), getScreenY(rightY));
            }
            
            g2d.setColor(Color.RED);
            g2d.fillOval(p1ScreenX - 6, p1ScreenY - 6, 12, 12);
            
            if (showSecant) {
                g2d.setColor(new Color(0, 150, 0));
                g2d.fillOval(p2ScreenX - 6, p2ScreenY - 6, 12, 12);
            }
        }
    }
}