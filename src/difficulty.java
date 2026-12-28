import javax.swing.*;
import java.awt.*;

/**
 * Top bar with a ButtonGroup toggle for filtering questions by difficulty.
 */
public class difficulty extends JPanel {

    private static final String[] LEVELS = { "All", "Easy", "Medium", "Hard" };

    private final home owner;

    public difficulty(home owner) {
        this.owner = owner;
        setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        setBackground(new Color(255, 200, 200));

        JLabel label = new JLabel("Difficulty:");
        label.setFont(new Font("Apple Chancery", Font.BOLD, 16));
        add(label);

        ButtonGroup group = new ButtonGroup();
        for (String level : LEVELS) {
            JToggleButton btn = createToggle(level);
            group.add(btn);
            add(btn);
            if (level.equals("All")) 
            {
                btn.setSelected(true);
            }
        }
    }

    private JToggleButton createToggle(String level) {
        JToggleButton btn = new JToggleButton(level);
        btn.setFont(new Font("Apple Chancery", Font.PLAIN, 15));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(80, 28));

        //btn.addActionListener(e -> owner.filterByDifficulty(level));

        // Highlight selected state via item listener so color updates immediately
        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(difficultyColor(level));
                btn.setForeground(Color.BLACK);
                btn.setFont(btn.getFont().deriveFont(Font.BOLD));
            } else {
                btn.setBackground(null);
                btn.setForeground(Color.BLACK);
                btn.setFont(btn.getFont().deriveFont(Font.PLAIN));
            }
        });

        return btn;
    }

    private Color difficultyColor(String level) {
        switch (level) {
            case "Easy":   return new Color(56, 142, 60);
            case "Medium": return new Color(245, 124, 0);
            case "Hard":   return new Color(198, 40, 40);
            default:       return new Color(55, 71, 150);
        }
    }
}
