package com.musicapp.view.gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;

public class SplashPanel extends JPanel {
    private float opacity = 0f;
    private Image logo;
    private Runnable onComplete;

    public SplashPanel(Runnable onComplete) {
        this.onComplete = onComplete;
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        
        try {
            logo = ImageIO.read(new File("javazic.png"));
        } catch (Exception e) {}
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        
        // Ensure black background
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        if (logo != null) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            
            // Logo size relative to panel (Maintain Aspect Ratio)
            double imgW = logo.getWidth(null);
            double imgH = logo.getHeight(null);
            double ratio = imgW / imgH;
            
            int targetH = getHeight() / 3;
            int targetW = (int)(targetH * ratio);
            
            // If too wide, cap at width
            if (targetW > getWidth() * 0.8) {
                targetW = (int)(getWidth() * 0.8);
                targetH = (int)(targetW / ratio);
            }
            
            int x = (getWidth() - targetW) / 2;
            int y = (getHeight() - targetH) / 2;
            g2.drawImage(logo, x, y, targetW, targetH, null);
        }
        g2.dispose();
    }

    public void start() {
        opacity = 0f;
        
        // 0.4s fade in
        Timer fadeIn = new Timer(20, e -> {
            opacity += 0.05f;
            if (opacity >= 1.0f) {
                opacity = 1.0f;
                ((Timer)e.getSource()).stop();
                
                // 1.2s hold
                Timer hold = new Timer(1200, ex -> {
                    // 0.4s fade out
                    Timer fadeOut = new Timer(20, eye -> {
                        opacity -= 0.05f;
                        if (opacity <= 0f) {
                            opacity = 0f;
                            ((Timer)eye.getSource()).stop();
                            if (onComplete != null) onComplete.run();
                        }
                        repaint();
                    });
                    fadeOut.start();
                });
                hold.setRepeats(false);
                hold.start();
            }
            repaint();
        });
        fadeIn.start();
    }
}
