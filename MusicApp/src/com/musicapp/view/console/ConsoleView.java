package com.musicapp.view.console;

import com.musicapp.view.IView;
import java.util.Scanner;

public class ConsoleView implements IView {
    private Scanner scanner;

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void displayMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void displayError(String error) {
        System.err.println("ERREUR: " + error);
        try { Thread.sleep(100); } catch (InterruptedException e) {}
    }

    @Override
    public String getInput(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }
    
    @Override
    public int getIntInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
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
