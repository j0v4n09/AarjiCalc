import javax.swing.*;
import java.awt.*;
import java.net.URL;
import javax.sound.sampled.*;

public class CalcRunner {
    public static Clip backgroundMusic;

    /** Plays theme.wav if it is in the project folder. The app works without it. */
    private static void startMusic() {
        try {
            URL url = CalcRunner.class.getResource("theme.wav");
            if(url == null) return; // no file, skip
            AudioInputStream audio = AudioSystem.getAudioInputStream(url);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audio);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY); // loops forever
        } catch(Exception e) {
            System.out.println("Music failed: " + e.getMessage());
            backgroundMusic = null;
        }
    }

    private static void stopMusic() {
        if(backgroundMusic != null) backgroundMusic.stop();
    }

    /** Restarts the launcher music when a window's Back button is pressed. */
    public static void resumeMusic() {
        if(backgroundMusic == null) return;
        backgroundMusic.setFramePosition(0);
        backgroundMusic.start();
    }

    public static void main(String[] args) {
        
        startMusic();

        SwingUtilities.invokeLater(() -> {
            // main launcher window
            JFrame launcher = new JFrame("AarjiCalc");
            launcher.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            launcher.setSize(400, 300);
            launcher.setLayout(new BorderLayout());

            // title
            JLabel title = new JLabel("AarjiCalc", SwingConstants.CENTER);
            title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24));
            title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            launcher.add(title, BorderLayout.NORTH);

            // subtitle
            JLabel sub = new JLabel("Select a mode to begin", SwingConstants.CENTER);
            sub.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));

            // buttons panel
            JPanel buttons = new JPanel();
            buttons.setLayout(new GridLayout(4, 1, 10, 10));
            buttons.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

            JButton riemannBtn = new JButton("Riemann Sum Visualizer");
            JButton taylorBtn  = new JButton("Taylor Series Visualizer");
            JButton practiceBtn = new JButton("Practice Problems");
            JButton derivBtn    = new JButton("Derivative Visualizer");

            // style buttons
            java.awt.Font btnFont = new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16);
            riemannBtn.setFont(btnFont);
            taylorBtn.setFont(btnFont);
            practiceBtn.setFont(btnFont);
            derivBtn.setFont(btnFont);
            

            // actions
            riemannBtn.addActionListener(e -> {
                stopMusic();
                launcher.setVisible(false);
                new ReimannVisualizer(launcher).setVisible(true);
            });

            taylorBtn.addActionListener(e -> {
                stopMusic();
                launcher.setVisible(false);
                new TaylorVisualizer(launcher).setVisible(true);
            });

            practiceBtn.addActionListener(e -> {
                stopMusic();
                launcher.setVisible(false);
                home frame = new home(launcher);
                frame.setVisible(true);
            });
            
            derivBtn.addActionListener(e -> {
                stopMusic();
                launcher.setVisible(false);
                new DerivativeVisualizer(launcher).setVisible(true);
            });
            
            buttons.add(riemannBtn);
            buttons.add(taylorBtn);
            buttons.add(practiceBtn);
            buttons.add(derivBtn);

            launcher.add(sub, BorderLayout.CENTER);
            launcher.add(buttons, BorderLayout.SOUTH);
            launcher.setLocationRelativeTo(null); // center on screen
            launcher.setVisible(true);
        });
    }
}
