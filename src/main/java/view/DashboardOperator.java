package view;

import javax.swing.SwingUtilities;

public class DashboardOperator extends DashboardBase {

    public DashboardOperator() {
        super("OPERATOR", false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardOperator().setVisible(true));
    }
}