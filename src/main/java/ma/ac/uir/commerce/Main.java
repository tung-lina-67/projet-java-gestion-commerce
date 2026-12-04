package ma.ac.uir.commerce;

import ma.ac.uir.commerce.ui.CommerceFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    CommerceFrame fenetre = new CommerceFrame();
                    fenetre.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}