package poiApp.view.views;

import poiApp.model.PoiDto;

import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class MainView {
    private final JPanel view = new JPanel(new BorderLayout());
    private final JPanel mainbar, topbar;
    private final JPanel poiPanel;
    private JButton searchPosBtn, createNewBtn, searchIdBtn, deleteIdBtn;
    private JButton printFileBtn, generateBtn, saveCsvBtn, saveAndExitBtn;

    public MainView() {
        this.mainbar = new JPanel(new BorderLayout());
        this.topbar = new JPanel(new BorderLayout());

        this.mainbar.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        this.topbar.setBorder(BorderFactory.createEmptyBorder(5,5,10,5));

        this.poiPanel = new JPanel();
        this.poiPanel.setLayout(new BoxLayout(this.poiPanel, BoxLayout.Y_AXIS));

        this.view.add(this.mainbar, BorderLayout.CENTER);
        this.view.add(this.topbar, BorderLayout.NORTH);

        this.mainbarSetUp();
        this.topbarSetUp();
    }

    public JPanel getView() {
        return this.view;
    }
    private void topbarSetUp() {
        this.searchPosBtn = new JButton("Hľadať Pozíciu");
        this.createNewBtn = new JButton("Vytvoriť POI");
        this.searchIdBtn = new JButton("Hľadať ID");
        this.deleteIdBtn = new JButton("Odstrániť ID");

        this.printFileBtn = new JButton("Vypísať Súbor");
        this.generateBtn = new JButton("Generovať");
        this.saveCsvBtn = new JButton("Uložiť CSV");
        this.saveAndExitBtn = new JButton("Uložiť a Ukončiť");


        JPanel btns = new JPanel(new GridLayout(1, 7, 5, 5));
        btns.add(this.searchPosBtn);
        btns.add(this.createNewBtn);
        btns.add(this.searchIdBtn);
        btns.add(this.deleteIdBtn);

        btns.add(this.printFileBtn);
        btns.add(this.generateBtn);
        btns.add(this.saveCsvBtn);
        btns.add(this.saveAndExitBtn);
        btns.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));

        this.topbar.add(btns);
    }
    private void mainbarSetUp() {
        JScrollPane scrollPane = new JScrollPane(this.poiPanel);

        this.mainbar.add(scrollPane);
    }


    public void setPois(List<PoiDto> pois, Consumer<PoiDto> onDeleteBtn, Consumer<PoiDto> onEditBtn) {
        this.poiPanel.removeAll();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        for (var p : pois) {
            String[] values = {
                    /*p.getName(),
                    p.getDescription(),
                    p.getAddress(),
                    String.valueOf(p.getLatitude()),
                    String.valueOf(p.getLongitude()),
                    p.getCreatedAt().format(format),
                    p.getUpdatedAt().format(format)*/
            };
            JPanel row = this.createRow(values, createButtons(p, onDeleteBtn, onEditBtn));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            this.poiPanel.add(row);
        }

        this.poiPanel.revalidate();
        this.poiPanel.repaint();
    }
    private JPanel createRow(String[] values, JComponent btns) {
        JPanel row = new JPanel(new BorderLayout());
        String[] headerValues = new String[]{"Názov", "Popis", "Adresa", "Geo. Šírka", "Geo. Dĺžka", "Vytvorené", "Upravené"};

        JPanel cells = new JPanel(new GridLayout(1, values.length, 0, 0));
        for (int i = 0; i < values.length; i++) {
            JPanel cell = new JPanel(new BorderLayout());

            JLabel head = new JLabel(headerValues[i]);
            head.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
            head.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel val = new JLabel(values[i], SwingConstants.CENTER);
            val.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));


            cell.add(head, BorderLayout.NORTH);
            cell.add(val, BorderLayout.CENTER);
            cell.setBorder(BorderFactory.createLineBorder(Color.BLUE));

            cells.add(cell);
        }

        row.add(cells, BorderLayout.CENTER);
        row.add(btns, BorderLayout.EAST);

        return row;
    }
    private JPanel createButtons(PoiDto poi, Consumer<PoiDto> onDelelte, Consumer<PoiDto> onEdit) {
        JButton deleteBtn = new JButton("✕");
        deleteBtn.addActionListener(e -> onDelelte.accept(poi));

        JButton editBtn = new JButton("✎");
        editBtn.addActionListener(e -> onEdit.accept(poi));

        JPanel buttons = new JPanel(new GridLayout(2, 0));
        buttons.add(deleteBtn);
        buttons.add(editBtn);

        return buttons;
    }


    public JButton getSearchPosBtn() { return this.searchPosBtn; }
    public JButton getCreateNewBtn() { return this.createNewBtn; }
    public JButton getSearchIdBtn() { return this.searchIdBtn; }
    public JButton getDeleteIdBtn() { return this.deleteIdBtn; }
    public JButton getPrintFileBtn() { return this.printFileBtn; }
    public JButton getGenerateBtn() { return this.generateBtn; }
    public JButton getSaveCsvBtn() { return this.saveCsvBtn; }
    public JButton getSaveAndExitBtn() { return this.saveAndExitBtn; }
}
