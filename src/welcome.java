import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Splash/welcome screen shown before the main question panel.
 */
public class welcome extends JPanel {

    public welcome(home owner) {
        setLayout(new GridBagLayout());
        //setBackground(new Color(255, 250, 150));
        setBackground(new Color(255, 200, 200));
        
        //a
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        // ── Logo image ────────────────────────────────────────────────────────
        // Loads logo.png from the project folder and scales it to 300 x 300 px
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = loadLogo(400, 400);
        if (logoIcon != null) logoLabel.setIcon(logoIcon);
        gbc.gridy = 0;
        add(logoLabel, gbc);

        // ── Main title ────────────────────────────────────────────────────────
        JLabel title = new JLabel("Welcome to AarjiCalc!");
        title.setFont(new Font("Apple Chancery", Font.BOLD, 42));
        title.setForeground(new Color(40, 80, 40));
        gbc.gridy = 1;
        add(title, gbc);
        
                // ── Start button ──────────────────────────────────────────────────────
        JButton startButton = new JButton("Let's get started!");
        startButton.setFont(new Font("Apple Chancery", Font.BOLD, 18));
        startButton.setBackground(new Color(245, 185, 185));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setOpaque(true);
        startButton.setPreferredSize(new Dimension(220, 45));
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> owner.showMainContent());

        gbc.gridy = 6;
        gbc.insets = new Insets(28, 20, 12, 20);
        add(startButton, gbc);
    }

    /**
     * Loads logo.png from the project folder and scales it to the given size.
     * Returns null (silently) if the file isn't found yet, so the rest of
     * the welcome screen still displays normally.
     */
    private ImageIcon loadLogo(int width, int height) {
        // Try loading from the classpath (works in BlueJ when logo.png is in the project folder)
        URL resource = getClass().getResource("logo.png");
        if (resource == null) return null;
        Image scaled = new ImageIcon(resource).getImage()
                           .getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
