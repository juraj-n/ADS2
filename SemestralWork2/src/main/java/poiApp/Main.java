package poiApp;

import poiApp.presenter.PoiAppNavigator;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        PoiAppNavigator navigator = new PoiAppNavigator();
        navigator.startApp();
    }
}
