package poiApp.presenter;

import poiApp.AppConstants;
import poiApp.model.records.Poi;
import poiApp.model.PoiDto;
import poiApp.model.PoiModel;
import poiApp.model.records.PoiPosition;
import poiApp.view.dialogs.*;
import poiApp.view.views.MainView;
import poiApp.view.windows.PrintFileWindow;
import poiApp.view.windows.SaveCsvWindow;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class MainPresenter {
    private final PoiAppNavigator navigator;
    private final MainView view = new MainView();
    private final PoiModel model;
    private List<PoiDto> currentDtos;

    public MainPresenter(PoiModel model, PoiAppNavigator navigator) {
        this.navigator = navigator;
        this.model = model;

        this.view.getSearchPosBtn().addActionListener(e -> this.onSearchPosBtn());
        this.view.getCreateNewBtn().addActionListener(e -> this.onCreateBtn());
        this.view.getSearchIdBtn().addActionListener(e -> this.onSearchIdBtn());
        this.view.getDeleteIdBtn().addActionListener(e -> this.onDeleteIdBtn());

        this.view.getPrintFileBtn().addActionListener(e -> this.onPrintFileBtn());
        this.view.getGenerateBtn().addActionListener(e -> this.onGenerateBtn());
        this.view.getSaveCsvBtn().addActionListener(e -> this.onSaveCsvBtn());
        this.view.getSaveAndExitBtn().addActionListener(e -> this.onSaveAndExitBtn());
    }

    public JPanel getView() {
        return this.view.getView();
    }
    private void updateMainbar() {
        this.view.setPois(this.currentDtos, this::onEditDtoBtn);
    }

    // Mainbar Edit
    private void onEditDtoBtn(PoiDto dto) {
        EditPoiDialog dialog = new EditPoiDialog(this.navigator.getFrame(), "Upraviť POI", dto);
        dialog.getSubmitBtn().addActionListener(e -> this.onEditForm(
                dialog,
                dto,
                dialog.getName(),
                dialog.getDescription()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onEditForm(EditPoiDialog dialog, PoiDto dto, String name, String desc) {
        if(name == null || name.isBlank()) {
            dialog.showError("Názov nesmie byť prázdny!");
            return;
        }
        if(name.length() > AppConstants.NAME_LENGTH) {
            dialog.showError("Dlhý názov (Max " + AppConstants.NAME_LENGTH + " znakov)!");
            return;
        }
        if(desc == null || desc.isBlank()) {
            dialog.showError("Popis nesmie byť prázdny");
            return;
        }
        if(desc.length() > AppConstants.DESC_LENGTH) {
            dialog.showError("Dlhý popis (Max " + AppConstants.DESC_LENGTH + " znakov)!");
            return;
        }

        Poi poi = this.model.find(dto.getId());
        this.model.delete(poi.getId());
        Poi updatedPoi = new Poi();
        updatedPoi.setId(poi.getId());
        updatedPoi.setName(poi.getName());
        updatedPoi.setDesc(poi.getDesc());
        updatedPoi.setLatitude(poi.getLatitude());
        updatedPoi.setLongitude(poi.getLongitude());
        updatedPoi.setCreatedAt(poi.getCreatedAt());
        updatedPoi.setUpdatedAt(LocalDateTime.now());
        this.model.insert(updatedPoi);

        PoiPosition poiPos = this.model.find(dto.getLatitude(), dto.getLongitude());
        this.model.delete(poiPos.getLatitude(), poiPos.getLongitude());
        PoiPosition updatedPoiPos = new PoiPosition(poiPos.getLatitude(), poiPos.getLongitude());
        for (int i = 0; i < poiPos.getPoiCount(); i++) {
            boolean edited = poiPos.getId(i) == poi.getId();
            updatedPoiPos.insert(
                    poiPos.getId(i),
                    edited ? name : poiPos.getName(i),
                    edited ? desc : poiPos.getDesc(i),
                    poiPos.getCreatedAt(i),
                    edited ? LocalDateTime.now() : poiPos.getUpdatedAt(i)
            );
        }
        this.model.insert(updatedPoiPos);

        this.currentDtos = this.model.convertToDtos(updatedPoiPos);

        dialog.close();
        this.updateMainbar();
    }


    // Topbar Buttons
    private void onSearchPosBtn() {
        SearchPosDialog dialog = new SearchPosDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onSearchPosForm(
                dialog,
                dialog.getLatitude(),
                dialog.getLongitude()));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onSearchPosForm(SearchPosDialog dialog, String latitude, String longitude) {
        try {
            double lat = Double.parseDouble(latitude);
            double lon = Double.parseDouble(longitude);

            PoiPosition poiPos = this.model.find(lat, lon);
            this.currentDtos = this.model.convertToDtos(poiPos);

            dialog.close();
            this.updateMainbar();
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát [123.456789]");
        }
    }


    private void onCreateBtn() {
        CreatePoiDialog dialog = new CreatePoiDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onCreateForm(
                dialog,
                dialog.getName(),
                dialog.getDescription(),
                dialog.getLatitude(),
                dialog.getLongitude()));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onCreateForm(CreatePoiDialog dialog, String name, String desc, String lat, String lon) {
        if(name == null || name.isBlank()) {
            dialog.showError("Názov nesmie byť prázdny!");
            return;
        }
        if(name.length() > AppConstants.NAME_LENGTH) {
            dialog.showError("Dlhý názov (Max " + AppConstants.NAME_LENGTH + " znakov)!");
            return;
        }
        if(desc == null || desc.isBlank()) {
            dialog.showError("Popis nesmie byť prázdny");
            return;
        }
        if(desc.length() > AppConstants.DESC_LENGTH) {
            dialog.showError("Dlhý popis (Max " + AppConstants.DESC_LENGTH + " znakov)!");
            return;
        }
        if((lat.length() - lat.indexOf(".") - 1) > 5 ||
                (lon.length() - lon.indexOf(".") - 1) > 5) {
            dialog.showError("Maximálny počet desatinných miest je 5!");
            return;
        }
        double latitude, longitude;
        try {
            latitude = Double.parseDouble(lat);
            longitude = Double.parseDouble(lon);
        } catch(NumberFormatException nfex) {
            dialog.showError("Nesprávny formát [123.12345]!");
            return;
        }
        if(latitude < -90 || latitude > 90) {
            dialog.showError("Geo. šírka musí byť v rozmedzí <-90, 90>!");
            return;
        }
        if(longitude < -180 || longitude > 180) {
            dialog.showError("Geo. dĺžka musí byť v rozmedzí <-180, 180>!");
            return;
        }
        long id;
        try {
            id = PoiMiscMethods.getNextId();
        } catch (IllegalStateException isex) {
            dialog.showError("Nepodarilo sa vytvoriť POI!");
            return;
        }

        PoiPosition posPoi = this.model.find(latitude, longitude);
        if (posPoi != null) {
            if (posPoi.isFull()) {
                dialog.showError("Na pozícii sa už nachádzajú 2 POI!");
                return;
            }
            posPoi.insert(id, name, desc, LocalDateTime.now(), LocalDateTime.now());
            if (!this.model.update(posPoi)) {
                dialog.showError("Nepodarilo sa vytvoriť POI!");
                return;
            }
        } else {
            posPoi = new PoiPosition(latitude, longitude, id, name, desc);
            if (!this.model.insert(posPoi)) {
                dialog.showError("Nepodarilo sa vytvoriť POI!");
                return;
            }
        }

        Poi poi = new Poi();
        poi.setId(id);
        poi.setName(name);
        poi.setDesc(desc);
        poi.setLatitude(latitude);
        poi.setLongitude(longitude);

        this.model.insert(poi);

        dialog.close();
    }


    private void onSearchIdBtn() {
        IdDialog dialog = new IdDialog(this.navigator.getFrame(), "Vyhľadať podľa ID");
        dialog.getSubmitBtn().addActionListener(e -> this.onSearchIdForm(
                dialog,
                dialog.getId()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onSearchIdForm(IdDialog dialog, String id) {
        if (id == null || id.isBlank()) {
            dialog.showError("ID nesmie byť prázdne!");
            return;
        }
        long idLong;
        try {
            idLong = Long.parseLong(id);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát!");
            return;
        }

        Poi poi = this.model.find(idLong);
        if (poi != null)
            this.currentDtos = this.model.convertToDtos(poi);
        else {
            dialog.showError("POI so zadaným ID neexistuje!");
            return;
        }

        dialog.close();
        this.updateMainbar();
    }


    private void onDeleteIdBtn() {
        IdDialog dialog = new IdDialog(this.navigator.getFrame(), "Vyradiť podľa ID");
        dialog.getSubmitBtn().addActionListener(e -> this.onDeleteIdFrom(
                dialog,
                dialog.getId()
        ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onDeleteIdFrom(IdDialog dialog, String id) {
        if (id == null || id.isBlank()) {
            dialog.showError("ID nesmie byť prázdne!");
            return;
        }
        long idLong;
        try {
            idLong = Long.parseLong(id);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát!");
            return;
        }

        // Find in ID File
        Poi poi = this.model.find(idLong);
        if (poi == null) {
            dialog.showError("POI so zadaným ID neexistuje!");
            return;
        }
        // Find in Pos File
        PoiPosition poiPos = this.model.find(poi.getLatitude(), poi.getLongitude());

        // Remove from both files
        this.model.delete(poi.getId());
        this.model.delete(poiPos.getLatitude(), poiPos.getLongitude());

        // Insert back to Pos File if POI with equal position still exists
        if (poiPos.getPoiCount() >= 1) {
            poiPos.remove(idLong);
            this.model.insert(poiPos);
        }

        if (this.currentDtos != null)
            this.currentDtos.removeIf(dto -> dto.getId() == poi.getId());

        dialog.close();
        this.updateMainbar();
    }


    private void onGenerateBtn() {
        GenerateDialog dialog = new GenerateDialog(this.navigator.getFrame());
        dialog.getSubmitBtn().addActionListener(e -> this.onGenerateForm(
                dialog,
                dialog.getCount()
                ));
        dialog.getCancelBtn().addActionListener(e -> dialog.close());
        dialog.show();
    }
    private void onGenerateForm(GenerateDialog dialog, String count) {
        int num = 0;
        try {
            num = Integer.parseInt(count);
        } catch (NumberFormatException nfex) {
            dialog.showError("Nesprávny formát čísla!");
            return;
        }

        String[] names = {"Hrad", "Rozhľadňa", "Jaskyňa", "Vodopád", "Kaviareň"};
        String[] descs = {"Super", "Pekný výhľad", "Tiché miesto", "Vstup Zdarma", "Nič Moc"};

        Random generator = new Random();
        int created = 0;
        while (created < num) {
            long id = PoiMiscMethods.getNextId();
            String name = names[generator.nextInt(names.length)];
            String desc = descs[generator.nextInt(descs.length)];
            double latitude = generator.nextLong(-9_000_000, 9_000_001) / 100_000.0;
            double longitude = generator.nextLong(-18_000_000, 18_000_001) / 100_000.0;


            PoiPosition poiPos = new PoiPosition(latitude, longitude, id, name, desc);
            if (!this.model.insert(poiPos))
                continue;

            Poi poi = new Poi();
            poi.setId(id);
            poi.setName(name);
            poi.setDesc(desc);
            poi.setLatitude(latitude);
            poi.setLongitude(longitude);

            this.model.insert(poi);

            created++;
        }
        dialog.close();
    }


    private void onPrintFileBtn() {
       PrintFileWindow printFileWindow = new PrintFileWindow(this.navigator.getFrame());
        printFileWindow.setContent(this.model.getIdFile().printFile(), this.model.getPosFile().printFile());
        printFileWindow.show();
    }


    private void onSaveCsvBtn() {
        boolean success;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(AppConstants.DATA_DIR + PoiMiscMethods.currentEvd + ".csv"))) {
            PoiMiscMethods.appendCsvFile();

            bw.write("id;name;description;lat;lon;created_at;updated_at");
            bw.newLine();

            long maxId = PoiMiscMethods.getNextId();
            for (int i = 0; i < maxId; i++) {
                Poi poi = this.model.find(i);
                if (poi != null) {
                    // TODO: add toCsv method to records
                    bw.write(String.valueOf(poi.getId()));
                    bw.write(";");
                    bw.write(poi.getName());
                    bw.write(";");
                    bw.write(poi.getDesc());
                    bw.write(";");
                    bw.write(String.valueOf(poi.getLatitude()));
                    bw.write(";");
                    bw.write(String.valueOf(poi.getLongitude()));
                    bw.write(";");
                    bw.write(String.valueOf(poi.getCreatedAt()));
                    bw.write(String.valueOf(poi.getUpdatedAt()));
                    bw.newLine();
                }
            }
            success = true;
        } catch (IOException | IllegalStateException ex) {
            success = false;
        }

        SaveCsvWindow window = new SaveCsvWindow(this.navigator.getFrame(), success);
    }

    private void onSaveAndExitBtn() {
        this.model.save();
        this.navigator.onSaveAndExit();
    }
}
