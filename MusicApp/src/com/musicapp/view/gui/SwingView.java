package com.musicapp.view.gui;

import com.musicapp.view.IView;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class SwingView implements IView {

    public SwingView() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
    }

    @Override
    public void displayMessage(String message) {
        if (message.contains("\n") || message.length() > 80) {
            javax.swing.JTextArea textArea = new javax.swing.JTextArea(message);
            textArea.setEditable(false);
            textArea.setOpaque(false);
            javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(textArea);
            scrollPane.setPreferredSize(new java.awt.Dimension(400, 300));
            scrollPane.setBorder(null);
            JOptionPane.showMessageDialog(null, scrollPane, "Information Musicale", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, message, "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void displayError(String error) {
        JOptionPane.showMessageDialog(null, error, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public String getInput(String prompt) {
        String input = JOptionPane.showInputDialog(null, prompt, "Saisie requise", JOptionPane.QUESTION_MESSAGE);
        return input == null ? "" : input.trim();
    }
    
    @Override
    public int getIntInput(String prompt, int min, int max) {
        while (true) {
            String input = JOptionPane.showInputDialog(null, prompt + " [" + min + "-" + max + "]:", "Choix requis", JOptionPane.QUESTION_MESSAGE);
            if (input == null || input.trim().isEmpty()) {
                displayError("Action annulée, retour automatique.");
                return max;
            }
            try {
                int value = Integer.parseInt(input.trim());
                if (value >= min && value <= max) {
                    return value;
                }
                displayError("Veuillez entrer un nombre entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                displayError("Entrée invalide. Veuillez saisir un nombre.");
            }
        }
    }
}
