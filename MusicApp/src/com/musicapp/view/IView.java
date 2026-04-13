package com.musicapp.view;

public interface IView {
    void displayMessage(String message);
    void displayError(String error);
    String getInput(String prompt);
    int getIntInput(String prompt, int min, int max);
}
