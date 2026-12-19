package com.campus.lostfound;

import com.campus.lostfound.ui.LoginFrame;
import com.campus.lostfound.util.UITheme;

import javax.swing.SwingUtilities;

/**
 * Main entry point for the Smart Campus Lost & Found System.
 */
public class Main {
    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
