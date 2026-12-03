package poiApp.view.windows;

import javax.swing.*;
import java.awt.*;

/**
 * Class represents the print file window where the contents of the Dynamic Hash Files are shown.
 *
 * @author Juraj Nižnanský
 * */
public class PrintFileWindow {
    private final JDialog window = new JDialog();
    private final JTextArea leftArea = new JTextArea();
    private final JTextArea rightArea = new JTextArea();

    public PrintFileWindow(JFrame owner) {
        this.leftArea.setEditable(false);
        this.rightArea.setEditable(false);
        this.leftArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        this.rightArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        this.leftArea.setForeground(Color.BLACK);
        this.rightArea.setForeground(Color.BLACK);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Súbor podľa ID"));
        left.add(new JScrollPane(this.leftArea));

        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Súbor podľa pozície"));
        right.add(new JScrollPane(this.rightArea));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.5);

        this.window.setTitle("Obsah súborov:");
        this.window.add(split);
        this.window.setSize(1024, 720);
        this.window.setLocationRelativeTo(owner);
    }

    public void setContent(String left, String right) {
        this.leftArea.setText(left);
        this.rightArea.setText(right);
    }
    public void show() {
        this.window.setVisible(true);
    }
}
