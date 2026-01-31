import database.Database;

import com.formdev.flatlaf.FlatLightLaf;
import ui.MainWindow;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Establecer Look and Feel del sistema
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Verificar conexión
        try {
            Database.getConnection();
            System.out.println("✓ Conexión a base de datos establecida");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error de conexión a base de datos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Lanzar GUI en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new MainWindow();
        });
    }
}