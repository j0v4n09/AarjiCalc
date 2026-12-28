import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.net.URL;
import javax.sound.sampled.*;

public class TaylorVisualizer extends JFrame {
    private MathFunction currentFunction = new TrigFunction(Trig.SIN, Mode.RADIAN);
    private int currentTerms = 1;
    private double center = 0.0;
    private JLabel errorLabel = new JLabel("");
    private JFrame home;
    private Clip backgroundMusic;
    
    public TaylorVisualizer(JFrame launcher) {
        
        this.home = launcher;
        
        JButton backBtn = new JButton("Back");

        backBtn.addActionListener(e -> {
            home.setVisible(true);
            backgroundMusic.stop();
            CalcRunner.backgroundMusic.setFramePosition(0);
            CalcRunner.backgroundMusic.start();
            dispose();
        });
        
        
        setTitle("Taylor Series Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLayout(new BorderLayout());

        TaylorPanel taylorPanel = new TaylorPanel();
        add(taylorPanel, BorderLayout.CENTER);

        // control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BorderLayout());

        // function buttons
        JPanel buttonPanel = new JPanel();
        String[] funcs = {"sin(x)", "cos(x)", "e^x", "ln(x)"};
        MathFunction[] mFuncs = {
            new TrigFunction(Trig.SIN, Mode.RADIAN),
            new TrigFunction(Trig.COS, Mode.RADIAN),
            new ExponentialFunction(Math.E, 1.0),
            new LogFunction(Math.E, 1.0)
        };

        for(int j = 0; j < funcs.length; j++) {
            final MathFunction mf = mFuncs[j];
            JButton btn = new JButton(funcs[j]);
            btn.addActionListener(e -> {
                currentFunction = mf;
                currentTerms = 1;
                taylorPanel.repaint();
            });
            buttonPanel.add(btn);
        }

        // input field
        JPanel inputPanel = new JPanel();
        JTextField funcField = new JTextField(15);
        JButton graphBtn = new JButton("Graph");
        graphBtn.addActionListener(e -> {
            try {
                currentFunction = (new InputParser((new Tokenizer(funcField.getText().trim())).tokenize()).parse());
                currentTerms = 1;
                errorLabel.setText("");
                taylorPanel.repaint();
            } catch(Exception ex) {
                errorLabel.setText("Invalid: " + ex.getMessage());
            }
        });
        inputPanel.add(new JLabel("f(x) = "));
        inputPanel.add(funcField);
        inputPanel.add(graphBtn);

        // center input
        JTextField centerField = new JTextField("0", 4);
        JButton centerBtn = new JButton("Set Center");
        centerBtn.addActionListener(e -> {
            try {
                center = Double.parseDouble(centerField.getText());
                currentTerms = 1;
                errorLabel.setText("");
                taylorPanel.repaint();
            } catch(NumberFormatException ex) {
                errorLabel.setText("Invalid center");
            }
        });
        inputPanel.add(new JLabel("  Center a="));
        inputPanel.add(centerField);
        inputPanel.add(centerBtn);

        // terms slider
        JPanel sliderPanel = new JPanel();
        JLabel termLabel = new JLabel("Terms: 1");
        JSlider termSlider = new JSlider(1, 20, 1);
        termSlider.addChangeListener(e -> {
            currentTerms = termSlider.getValue();
            termLabel.setText("Terms: " + currentTerms);
            taylorPanel.repaint();
        });

        sliderPanel.add(termLabel);
        sliderPanel.add(termSlider);
        sliderPanel.add(errorLabel);

        controlPanel.add(buttonPanel, BorderLayout.NORTH);
        controlPanel.add(inputPanel, BorderLayout.CENTER);
        controlPanel.add(sliderPanel, BorderLayout.SOUTH);
        controlPanel.add(backBtn, BorderLayout.WEST);
        add(controlPanel, BorderLayout.SOUTH);
        
        startMusic();
        setVisible(true);
    }
    
    public void startMusic() {
        try {
            URL url = getClass().getResource("Wii Shop Channel Main Theme (HQ) 4.wav");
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

    class TaylorPanel extends JPanel {
        private final double MIN_X = -10.0;
        private final double MAX_X = 10.0;
        private final double MIN_Y = -5.0;
        private final double MAX_Y = 5.0;

        public TaylorPanel() {
            setBackground(Color.WHITE);
        }

        private int getScreenX(double mathX) {
            return (int)((mathX - MIN_X) / (MAX_X - MIN_X) * getWidth());
        }

        private int getScreenY(double mathY) {
            return (int)(getHeight() - (mathY - MIN_Y) / (MAX_Y - MIN_Y) * getHeight());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                  RenderingHints.VALUE_ANTIALIAS_ON);

            drawGrid(g2d);
            drawAxes(g2d);
            drawOriginal(g2d);
            drawTaylor(g2d);
            drawInfo(g2d);
        }

        private void drawGrid(Graphics2D g2d) {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for(int i = (int)MIN_X; i <= (int)MAX_X; i++) {
                int sx = getScreenX(i);
                g2d.drawLine(sx, 0, sx, getHeight());
                if(i != 0) g2d.drawString(String.valueOf(i),
                    sx + 3, getScreenY(0) + 12);
                int sy = getScreenY(i);
                g2d.drawLine(0, sy, getWidth(), sy);
                if(i != 0) g2d.drawString(String.valueOf(i),
                    getScreenX(0) + 3, sy - 3);
            }
        }

        private void drawAxes(Graphics2D g2d) {
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(0, getScreenY(0), getWidth(), getScreenY(0));
            g2d.drawLine(getScreenX(0), 0, getScreenX(0), getHeight());
            // draw center point
            g2d.setColor(Color.GREEN);
            int cx = getScreenX(center);
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
            g2d.drawLine(cx, 0, cx, getHeight());
        }

        // draw original function in blue
        private void drawOriginal(Graphics2D g2d) {
            double[][] data = FunctionGrapher.sample(
                currentFunction, MIN_X, MAX_X, getWidth());
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2));
            for(int i = 0; i < data[0].length - 1; i++) {
                double y1 = data[1][i];
                double y2 = data[1][i+1];
                if(isVisible(y1) && isVisible(y2) &&
                   !Double.isNaN(y1) && !Double.isNaN(y2)) {
                    g2d.drawLine(getScreenX(data[0][i]),   getScreenY(y1),
                                 getScreenX(data[0][i+1]), getScreenY(y2));
                }
            }
        }

        // draw Taylor approximation in red
        private void drawTaylor(Graphics2D g2d) {
            try {
                TaylorPolynomial t = new TaylorPolynomial(
                    currentFunction, currentTerms, center);
                double[][] data = FunctionGrapher.sample(
                    t.getCurrentApprox(), MIN_X, MAX_X, getWidth());
                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(2));
                for(int i = 0; i < data[0].length - 1; i++) {
                    double y1 = data[1][i];
                    double y2 = data[1][i+1];
                    if(isVisible(y1) && isVisible(y2) &&
                       !Double.isNaN(y1) && !Double.isNaN(y2)) {
                        g2d.drawLine(getScreenX(data[0][i]),   getScreenY(y1),
                                     getScreenX(data[0][i+1]), getScreenY(y2));
                    }
                }
            } catch(Exception e) {
                // silently skip if Taylor fails
            }
        }

        // display info text
        private void drawInfo(Graphics2D g2d) {
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2d.drawString("f(x) = " + currentFunction.toString(), 10, 20);
            g2d.drawString("Terms: " + currentTerms, 10, 40);
            g2d.drawString("Center: " + center, 10, 60);

            // show current approximation
            try {
                TaylorPolynomial t = new TaylorPolynomial(
                    currentFunction, currentTerms, center);
                g2d.setColor(Color.RED);
                g2d.drawString("P(x) = " + t.getCurrentApprox().toString(),
                    10, 80);
            } catch(Exception e) {
                // skip
            }

            // legend
            g2d.setColor(Color.BLUE);
            g2d.drawString("— Original", getWidth() - 120, 20);
            g2d.setColor(Color.RED);
            g2d.drawString("— Taylor", getWidth() - 120, 40);
            g2d.setColor(Color.GREEN);
            g2d.drawString("— Center", getWidth() - 120, 60);
        }

        private boolean isVisible(double y) {
            return y > MIN_Y * 2 && y < MAX_Y * 2;
        }
    }
}