import gui.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Unit VI - Launch Swing on Event Dispatch Thread (correct u
        // way)
        javax.swing.SwingUtilities.invokeLater(MainFrame::new);
    }
}