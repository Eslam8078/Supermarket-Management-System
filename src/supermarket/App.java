package supermarket;

import supermarket.repository.DataStore;
import supermarket.ui.AppTheme;
import supermarket.ui.LoginFrame;

import javax.swing.*;
import java.nio.file.Paths;

public final class App {
    private App() {}

    public static void main(String[] args) {
        AppTheme.install();
        try {
            DataStore store = new DataStore(Paths.get("data"), Paths.get("legacy-data"));
            store.initialize();
            SwingUtilities.invokeLater(() -> new LoginFrame(new supermarket.service.AuthService(store)).setVisible(true));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "HyperMarket could not start.\n\n" + ex.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
