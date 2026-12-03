
package com.sinarmart;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sinar Mart POS");

            frame.setSize(900, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel(
                "Sinar Mart - Aplikasi Kasir",
                SwingConstants.CENTER
            );

            frame.add(label);
            frame.setVisible(true);
        });
    }
}
