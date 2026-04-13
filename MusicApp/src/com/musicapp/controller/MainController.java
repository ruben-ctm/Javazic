package com.musicapp.controller;

import com.musicapp.model.enums.Role;
import com.musicapp.model.entity.StandardUser;
import com.musicapp.model.service.AuthService;
import com.musicapp.view.IView;

public class MainController {
    private AuthService authService;
    private AuthController authController;
    private CatalogController catalogController;
    private PlaylistController playlistController;
    private AdminController adminController;
    private IView view;

    public MainController(AuthService authService, 
                          AuthController authController, 
                          CatalogController catalogController, 
                          PlaylistController playlistController,
                          AdminController adminController,
                          IView view) {
        this.authService = authService;
        this.authController = authController;
        this.catalogController = catalogController;
        this.playlistController = playlistController;
        this.adminController = adminController;
        this.view = view;
    }

    public void start() {
        view.displayMessage("=============================================");
        view.displayMessage("           Bienvenue sur Javazic !           ");
        view.displayMessage("=============================================");
        
        boolean exit = false;
        while (!exit) {
            if (!authService.isAuthenticated()) {
                exit = showVisitorMenu();
            } else {
                exit = showUserMenu();
            }
        }
        view.displayMessage("Merci d'avoir utilisé notre application. Au revoir !");
    }

    private boolean showVisitorMenu() {
        view.displayMessage("\n--- Menu Visiteur ---");
        view.displayMessage("1. Se connecter");
        view.displayMessage("2. Créer un compte");
        view.displayMessage("3. Continuer en tant que visiteur (Limite 5 titres)");
        view.displayMessage("4. Quitter");
        
        int choice = view.getIntInput("Votre choix", 1, 4);
        switch (choice) {
            case 1: authController.handleLogin(); return false;
            case 2: authController.handleRegister(); return false;
            case 3: authService.loginAsVisitor(); return false;
            case 4: return true;
        }
        return false;
    }

    private boolean showUserMenu() {
        Role role = authService.getCurrentUser().getRole();
        view.displayMessage("\n--- Menu Utilisateur (" + authService.getCurrentUser().getUsername() + ") ---");
        view.displayMessage("1. Explorer le catalogue");
        view.displayMessage("2. Rechercher un titre");
        
        int maxChoice = 4;
        if (role == Role.VISITOR) {
            view.displayMessage("3. S'inscrire pour débloquer l'écoute illimitée");
            view.displayMessage("4. Se déconnecter");
        } else if (role == Role.STANDARD) {
            view.displayMessage("3. Gérer mes playlists");
            view.displayMessage("4. Se déconnecter");
        } else if (role == Role.ADMIN) {
            view.displayMessage("3. Administration du catalogue");
            view.displayMessage("4. Se déconnecter");
        }

        int choice = view.getIntInput("Votre choix", 1, maxChoice);
        switch (choice) {
            case 1: catalogController.showAllSongs(); break;
            case 2: catalogController.searchSong(); break;
            case 3: 
                if (role == Role.VISITOR) {
                    authController.handleRegister();
                } else if (role == Role.STANDARD) {
                    playlistController.manageMyPlaylists((StandardUser) authService.getCurrentUser());
                } else {
                    adminController.showAdminMenu();
                }
                break;
            case 4: authController.handleLogout(); break;
        }
        return false;
    }
}
