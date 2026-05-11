package com.battlecity;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();

            JFrame frame = new JFrame("Battle City");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.requestFocus();
            game.requestFocusInWindow();

            GameLoop loop = new GameLoop(game);
            loop.start();
        });
    }
}
