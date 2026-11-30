package view;

import javax.swing.SwingUtilities;

public class DashboardAdmin extends DashboardBase {

    public DashboardAdmin() {
        super("ADMIN", true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardAdmin().setVisible(true));
    }
}