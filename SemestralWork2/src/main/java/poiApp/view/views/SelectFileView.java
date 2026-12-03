package poiApp.view.views;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.List;

/**
 * View (Swing) where user selects or creates new evidences.
 *
 * @author Juraj Nižnanský
 * */
public class SelectFileView {
    private final JPanel view;
    private final JPanel filesPanel;
    private final JButton newBtn;
    public SelectFileView() {
        this.view = new JPanel(new GridBagLayout());

        this.newBtn = new JButton("Nová Evidencia");
        this.filesPanel = new JPanel(new BorderLayout());
        this.filesPanel.setLayout(new BoxLayout(this.filesPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(this.filesPanel);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(newBtn, BorderLayout.SOUTH);
        content.setPreferredSize(new Dimension(500, 150));

        this.view.add(content);
    }

    /**
     * Shows all the files reqistered. Adds onSelected callback for choosing the file.
     *
     * @param fileNames names of the registered files
     * @param onSelected functional callback invoked when the corresponding file name is clicked
     * */
    public void setFiles(List<String> fileNames, Consumer<String> onSelected) {
        for (String name : fileNames) {
            JPanel row = new JPanel(new BorderLayout());

            JButton selectButton = new JButton("Vybrať");
            selectButton.addActionListener(e -> onSelected.accept(name));

            row.add(new JLabel(name), BorderLayout.CENTER);
            row.add(selectButton, BorderLayout.EAST);

            this.filesPanel.add(row);
        }
    }
    public JPanel getView() {
        return this.view;
    }
    public JButton getNewBtn() {
        return this.newBtn;
    }
}
