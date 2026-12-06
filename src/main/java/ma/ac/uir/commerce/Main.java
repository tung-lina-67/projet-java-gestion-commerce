package ma.ac.uir.commerce;

import javax.swing.SwingUtilities;
import ma.ac.uir.commerce.ui.CommerceDesignFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    CommerceDesignFrame fenetre = new CommerceDesignFrame();
                    fenetre.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}