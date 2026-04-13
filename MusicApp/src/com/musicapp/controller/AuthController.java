package com.musicapp.controller;

import com.musicapp.model.service.AuthService;
import com.musicapp.view.IView;

public class AuthController {
    private AuthService authService;
    private IView view;

    public AuthController(AuthService authService, IView view) {
        this.authService = authService;
        this.view = view;
    }

    public boolean handleLogin() {
        String username = view.getInput("Nom d'utilisateur :");
        String password = view.getInput("Mot de passe :");
        try {
            authService.login(username, password);
            view.displayMessage("Connexion réussie. Bienvenue, " + username + " !");
            return true;
        } catch (IllegalArgumentException e) {
            view.displayError(e.getMessage());
            return false;
        }
    }

    public void handleRegister() {
        String username = view.getInput("Choisissez un nom d'utilisateur :");
        String password = view.getInput("Choisissez un mot de passe :");
        try {
            int mode = view.getIntInput("Type de compte (1:Standard, 2:Admin)", 1, 2);
            if (mode == 2) authService.registerAdminUser(username, password);
            else authService.registerStandardUser(username, password);
            view.displayMessage("Inscription réussie ! Vous pouvez maintenant vous connecter.");
        } catch (IllegalArgumentException e) {
            view.displayError(e.getMessage());
        }
    }
    
    public void handleLogout() {
        authService.logout();
        view.displayMessage("Vous avez été déconnecté.");
    }
}
