package app;

import javax.swing.SwingUtilities;
import view.LoginPage;
import view.Tema;

public class Main {
    public static void main(String[] args) {
        Tema.pasang();
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}