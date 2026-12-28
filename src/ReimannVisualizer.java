// graphic Java Libraries
import javax.swing.*;
import java.awt.*;
import java.net.URL;
import javax.sound.sampled.*;

/**
 * The ReimannVisualizer class is a GUI Component that visualizes
 * the Riemann Sum Concept. The Riemann Sum is the use of rectangles to
 * estimate the area under the curve of a function, calculate the integral.
 * The class extends {@link JFrame} to provide a window where users can input
 * mathematical functions, adjust the bounds and number of rectangles,
 * and visualize the Left, Right, or Midpoint Riemann Sums. It also allows for
 * basic calculus operations like graphing derivatives and exact integrals.
 */
public class ReimannVisualizer extends JFrame {
    // private instance field, default values assigned
    
    /** number of rectangles for Riemann Sum */
    private int numRect = 10;
    
    /** boolean to check whether rectangles should be displayed or not */
    private boolean showRect = false; 
    
    /** JPanel that handles the drawing of the grid, functions, and rectangles */
    private GraphPanel graph;
    
    /** shows the current mathematical function shown on the screen (which is the graph, the default function is the sine function) */
    private MathFunction currentFunction = new TrigFunction(Trig.SIN, Mode.RADIAN); 
    
    /** the type of Riemann Calculation, left, right, or midpoint */
    private RiemannType riemannType = RiemannType.LEFT;
    
    /** Lower bound, starting x value, for Riemann Sum Calculation */
    private double boundsA = -10.0;
    
    /** Upper bound, ending x value, for the Riemann Sum Calculation */
    private double boundsB = 10.0;
    
    /** Label to display error messages such as domain errors or invalid inputs */
    private JLabel errorLabel = new JLabel("");
    
    /** label to display the calculated derivative of the current function */
    private JLabel derivLabel = new JLabel("f'(x) = ");
    
    /** label to display the calculated integral of the current function */
    private JLabel integralLabel = new JLabel("∫f(x)dx = ");
    
    /** the audio clip used for background music */
    private Clip backgroundMusic;
    
    /** A reference to main window application to allow the user to return to the home page */
    JFrame home;

    /**
     * Constructs a new RiemannVisualizer window and initalizes all UI Components.
     * @param launcher
     * The main home screen {@link JFrame} that launched this visualizer.
     * This is used by the back button to return to the home screen. 
     */
    public ReimannVisualizer(JFrame launcher) {
        
        this.home = launcher;
        
        JButton backBtn = new JButton("Back");

        backBtn.addActionListener(e -> {
            home.setVisible(true);
            stopMusic();
            CalcRunner.resumeMusic();
            dispose();
        });
        
        
        
        // Main Window Setup, THIS is the JFRAME
        setTitle("Reimann Sum Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLayout(new BorderLayout());
        
        graph = new GraphPanel();
        add(graph, BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BorderLayout());
        errorLabel.setForeground(Color.RED);
        
        
        JPanel buttonPanel = new JPanel();
        String[] funcs = {"Sine f(x) = sin(x)", "Cosine f(x) = cos(x)", "Tangent f(x) = tan(x)", "Logarithmic f(x) = log(x)", "Exponential f(x) = b^x"};
        for (String f : funcs) {
            JButton btn = new JButton(f);
            // lambda for each function button functionality
            // done this way so i dont have to do it 5x
            btn.addActionListener(e -> {
                if(f.equals("Sine f(x) = sin(x)"))
                    currentFunction = new TrigFunction(Trig.SIN, Mode.RADIAN);
                else if(f.equals("Cosine f(x) = cos(x)"))
                    currentFunction = new TrigFunction(Trig.COS, Mode.RADIAN);
                else if(f.equals("Exponential f(x) = b^x"))
                    currentFunction = new ExponentialFunction(Math.E, 1.0);
                else if(f.equals("Logarithmic f(x) = log(x)"))
                    currentFunction = new LogFunction(Math.E, 1.0);
                else if(f.equals("Tangent f(x) = tan(x)"))
                    currentFunction = new TrigFunction(Trig.TAN, Mode.RADIAN);
                showRect = false;
                graph.repaint();
            });
            buttonPanel.add(btn);
        }
        
        // num rectangles slider
        JPanel sliderPanel = new JPanel();
        sliderPanel.add(new JLabel("Amount of Rectanges:"));
        
        JTextField aField = new JTextField("-10", 4);
        JTextField bField = new JTextField("10", 4);
        JButton setBounds = new JButton("Set Bounds");
        
        setBounds.addActionListener(e -> {
            try {
                boundsA = Double.parseDouble(aField.getText());
                boundsB = Double.parseDouble(bField.getText());
                if(boundsA >= boundsB) {
                    errorLabel.setText("Error: a must be less than b");
                    return;
                }
                errorLabel.setText("");
                if(showRect) graph.repaint();
            } catch(NumberFormatException ex) {
                errorLabel.setText("Error: invalid bounds");
            }
        });
        
        sliderPanel.add(new JLabel("a:"));
        sliderPanel.add(aField);
        sliderPanel.add(new JLabel("b:"));
        sliderPanel.add(bField);
        sliderPanel.add(setBounds);
        
        JSlider slider = new JSlider(1, 1000, 10);
        sliderPanel.add(slider);
        
        JLabel sliderValueLabel = new JLabel("10");
        slider.addChangeListener(e -> {
            numRect = slider.getValue();
            sliderValueLabel.setText(String.valueOf(numRect));
            if(showRect) graph.repaint(); 
        });
        
        sliderPanel.add(sliderValueLabel);
        
        JButton visual = new JButton("Visualize!");
        visual.addActionListener(e -> {
            showRect = true;
            graph.repaint();
        });
        
        sliderPanel.add(visual);
        JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"LEFT", "RIGHT", "MID"});
            
        typeBox.addActionListener(e -> {
            String selected = (String) typeBox.getSelectedItem();
            if(selected.equals("LEFT"))       riemannType = RiemannType.LEFT;
            else if(selected.equals("RIGHT")) riemannType = RiemannType.RIGHT;
            else                              riemannType = RiemannType.MID;
            if(showRect) graph.repaint();
        });
        sliderPanel.add(new JLabel("Type:"));
        sliderPanel.add(typeBox);
        
        JPanel inputPanel = new JPanel();
        JTextField funcField = new JTextField(15);
        JButton graphBtn = new JButton("Graph");
        
        graphBtn.addActionListener(e -> {
            try {
                String text = funcField.getText().trim();
                if(text.isEmpty()) return;
                currentFunction = (new InputParser((new Tokenizer(text)).tokenize()).parse());
                errorLabel.setText("");
                showRect = false;
                graph.repaint();
            } catch(DomainError ex) {
                errorLabel.setText("Error: " + ex.getMessage());
            } catch(Exception ex) {
                errorLabel.setText("Invalid expression");
            }
        });
        
        inputPanel.add(new JLabel("f(x) = "));
        inputPanel.add(funcField);
        inputPanel.add(graphBtn);
        
        JPanel calcPanel = new JPanel();
        JButton derivBtn = new JButton("d/dx");
        JButton integralBtn = new JButton("∫ dx");
        
        derivBtn.addActionListener(e -> {
            try {
                MathFunction deriv = Calculator.differentiate(currentFunction);
                if(deriv != null) {
                    derivLabel.setText("f'(x) = " + deriv.toString());
                    // graph the derivative
                    currentFunction = deriv;
                    showRect = false;
                    graph.repaint();
                }
            } catch(UndefinedDerivativeError ex) {
                derivLabel.setText("f'(x) = undefined");
            }
        });
        
        integralBtn.addActionListener(e -> {
            MathFunction integral;
            try {
                integral = Calculator.integrate(currentFunction);
            } catch(MathError ex) {
                integralLabel.setText("∫f(x)dx = no formula found");
                return;
            }
            // no symbolic answer means this one came from a Taylor series
            String sign = (currentFunction.getIntegral() == null) ? " ≈ " : " = ";
            integralLabel.setText("∫f(x)dx" + sign + integral.toString());
            
            // graph the integral
            currentFunction = integral;
            showRect = false;
            graph.repaint();
        });
        
        calcPanel.add(derivBtn);
        calcPanel.add(derivLabel);
        calcPanel.add(integralBtn);
        calcPanel.add(integralLabel);
        
        
        // add everything together
        
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(inputPanel);
        centerPanel.add(calcPanel);
        centerPanel.add(errorLabel);
        

        controlPanel.add(centerPanel, BorderLayout.CENTER);
        controlPanel.add(buttonPanel, BorderLayout.NORTH);
        controlPanel.add(sliderPanel, BorderLayout.SOUTH);
        controlPanel.add(backBtn, BorderLayout.WEST);
        add(controlPanel, BorderLayout.SOUTH);
        startMusic();
    }
    
    /** 
     * Initializes and starts the background music.
     * Searches for the specific .wav file that is in the project folder. If it is 
     * found, an AudioInputStream is opened and the clip is looped continously.
     * Any audio initialization errors are caught and printed to the console. 
    */
    public void startMusic() {
        try {
            URL url = getClass().getResource("Plaza Theme 1 - StreetPass Mii Plaza copy.wav");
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
     * Stops the background music that is being played.
     */
    public void stopMusic() {
        if(backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }
    
    // the function drawing part
    /**
     * GraphPanel is a custom JPanel that is used to render the 
     * coordinate plane, the functions, and the Riemann Sum rectangles
     */
    class GraphPanel extends JPanel {
        // grid
        /** minimum x value for the coordinate plane */
        private final double MIN_X = -10.0;
        
        /** maximum x value for the coordinate plane */
        private final double MAX_X = 10.0;
        
        /** minimum y value for the coordinate plane */
        private final double MIN_Y = -10.0;
        
        /** max y value for the coordinate plane */
        private final double MAX_Y = 10.0;
        
        /**
         * Constructs a new GraphPanel and sets the background color to white as the default
         */
        public GraphPanel() {
            setBackground(Color.WHITE);
        }
        
        // current math function that is selected
        /**
         * Evaluates the current math function at the given x value.
         * @param x The input x value
         * @return The corresponding y-value or {@code Double.NaN} if a domain error occurs.
         */
        private double evaluate(double x) {
            try {
                return currentFunction.evaluate(x);
            } catch(MathError e) {
                return Double.NaN; // handle domain errors gracefully
            }
        }
        
        // pixel conversion X
        /**
         * Converts the math x coordinate into a graphical screen x coordinate which are pixels.
         * This method calculates how far along the mathematical x-axis the point is as a
         * percentage, and then scaling that percentage to the total pixel widthof the panel.
         * So it finds the percentage of where it is on the x axis, then scales it
         * to the point it should be on the screen.
         * @param mathX The theoretical x-coordinate from the function.
         * @return the corresponding x coordinate in pixels for the screen rendering.
         *
         */
        private int getScreenX (double mathX) {
            return (int) ((mathX - MIN_X) / (MAX_X - MIN_X) * getWidth());
        }
        
        // pixel conversion Y
        /**
         * Converts the math y coordinate into the y coordinate in pixels.
         * Swing starts drawing at (0,0) which is the top left corner of objects,
         * so the y-axis is inverted to get the proper points and coordinate.
         * This calculates the point's percentage along the y-axis, mathematical, and scales the 
         * percentage to the panel's pixel height then subtracts it from the total
         * height to invert the axis. This is done because of the y axis starts at the top left
         * corner.
         * @param mathY The calculated y coordinate from the function
         * @return The corresponding y-value in pixels for screen rendering
         */
        private int getScreenY(double mathY) {
            return (int) (getHeight() - (mathY - MIN_Y) / (MAX_Y - MIN_Y) * getHeight());
        }
        
        // overriding exisiting paintComponent method from JPanel
        /**
         * overriders the default JPanel behavior ro draw on the axes,
         * grid, curve, and riemann rectangles
         * @param g the Graphics context use fro drawing
         */
        @Override
        protected void paintComponent(Graphics g) {
            // line very imp, clears screen
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            /*
             * setRenderingHint defines how rendering engine should behave.
             * RenderingHints... is the property yhat controls geometry rendering quality, how edges are drawn in particular
             * renderingHints.val_antialias_on.. turns on the antialiasing algorithm.
             * and antialiasing algorithm smooths edges 
             */
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
            
            // draw the vertical lines and horizontal
            for (int i = (int)MIN_X; i <= (int)MAX_X; i++) {
                // vertical
                int screenX = getScreenX(i);
                g2d.drawLine(screenX, 0, screenX, getHeight());
                if (i != 0) {
                    g2d.drawString(String.valueOf(i), screenX + 3, getScreenY(0) + 12);
                }
                
                // horizontal
                int screenY = getScreenY(i);
                g2d.drawLine(0, screenY, getWidth(), screenY);
                if (i != 0) {
                    g2d.drawString(String.valueOf(i), getScreenX(0) + 3, screenY - 3);
                }
            }
            
            // label the axes
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(0, getScreenY(0), getWidth(), getScreenY(0));
            g2d.drawLine(getScreenX(0), 0, getScreenX(0), getHeight());
            
            // draw Reimann rect (if user clicks visualize)
            if(showRect) {
                // Riemann rectangles — use bounds
                g2d.setColor(Color.GREEN);
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, 
                                               BasicStroke.JOIN_BEVEL, 
                                               0, new float[]{5}, 0));
                g2d.drawLine(getScreenX(boundsA), 0, getScreenX(boundsA), getHeight());
                g2d.drawLine(getScreenX(boundsB), 0, getScreenX(boundsB), getHeight());
                double[][] rects = null;
                try {
                    rects = FunctionGrapher.riemannRectangles(
                        currentFunction, boundsA, boundsB, numRect, riemannType);
                    // draw rects...
                } catch(Exception ex) {
                    g2d.setColor(Color.RED);
                    g2d.drawString("Cannot compute: " + ex.getMessage(), 10, 80);
                }
                
                // area calculation — use bounds
                
                if(rects != null){
                    for(double[] rect : rects) {
                        int rectX = getScreenX(rect[0]);
                        int rectY = getScreenY(rect[1] + rect[3]);
                        int rectW = getScreenX(rect[0] + rect[2]) - rectX;
                        int rectH = Math.abs(getScreenY(rect[1]) - 
                                             getScreenY(rect[1] + rect[3]));
                        
                        g2d.setColor(new Color(255, 0, 0, 100));
                        g2d.fillRect(rectX, rectY, rectW, rectH);
                        g2d.setColor(Color.BLACK);
                        g2d.setStroke(new BasicStroke(1));
                        g2d.drawRect(rectX, rectY, rectW, rectH);
                    }
                }
                // compute and display area + error
                double area = 0, exact = 0, error = 0;
                boolean diverges = false;
                
                try {
                    area = Calculator.riemannSum(
                        currentFunction, boundsA, boundsB, numRect, riemannType);
                } catch(Exception ex) {
                    area = Double.NaN;
                }
                
                try {
                    exact = Calculator.definiteIntegral(
                        currentFunction, boundsA, boundsB);
                } catch(Exception ex) {
                    diverges = true;
                }
                
                error = Math.abs(area - exact);
                
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2d.drawString(Double.isNaN(area) ? 
                    "Riemann Area: N/A" : 
                    String.format("Riemann Area: %.4f", area), 10, 20);
                
                if(diverges || Double.isNaN(exact) || Double.isInfinite(exact)) {
                    g2d.setColor(Color.RED);
                    g2d.drawString("Exact Area: may diverge", 10, 40);
                    g2d.drawString("Error: N/A", 10, 60);
                } else {
                    g2d.setColor(Color.BLACK);
                    g2d.drawString(String.format("Exact Area:   %.4f", exact), 10, 40);
                    g2d.drawString(String.format("Error:        %.4f", error), 10, 60);
                }
            }
            
            // draw the curve
            // aka the hard part :(
           
            double[][] data = FunctionGrapher.sample(
                currentFunction, MIN_X, MAX_X, getWidth());
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2));
            
            for(int i = 0; i < data[0].length - 1; i++) {
                double y1 = data[1][i];
                double y2 = data[1][i+1];
                if(y1 > MIN_Y*2 && y1 < MAX_Y*2 && 
                   y2 > MIN_Y*2 && y2 < MAX_Y*2 &&
                   !Double.isNaN(y1) && !Double.isNaN(y2)) {
                    g2d.drawLine(
                        getScreenX(data[0][i]),   getScreenY(y1),
                        getScreenX(data[0][i+1]), getScreenY(y2)
                    );
                }
            }
        }
    }
}