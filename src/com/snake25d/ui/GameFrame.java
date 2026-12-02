package com.snake25d.ui;

import com.snake25d.audio.SoundEngine;
import com.snake25d.storage.HighScoreStore;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    public GameFrame() {
        super("Rắn Săn Mồi 2.5D — Modern Snake");
        HighScoreStore scoreStore = new HighScoreStore();
        SoundEngine soundEngine = new SoundEngine();
        GamePanel panel = new GamePanel(scoreStore, soundEngine);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(780, 570));
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                panel.stopLoop();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                panel.stopLoop();
            }
        });
    }
}
