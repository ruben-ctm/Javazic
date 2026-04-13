package com.musicapp.model.service;

import com.musicapp.dao.memory.UserDaoInMemory;
import com.musicapp.model.entity.Admin;
import com.musicapp.model.entity.StandardUser;
import com.musicapp.model.entity.Visitor;
import com.musicapp.model.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private UserDaoInMemory userDao;
    private User currentUser;

    public AuthService(UserDaoInMemory userDao) {
        this.userDao = userDao;
    }

    public User login(String username, String password) {
        Optional<User> userOpt = userDao.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().checkPassword(password)) {
            this.currentUser = userOpt.get();
            return this.currentUser;
        }
        throw new IllegalArgumentException("Identifiants incorrects.");
    }

    public User registerStandardUser(String username, String password) {
        if (userDao.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        }
        StandardUser newUser = new StandardUser(username, password);
        return userDao.create(newUser);
    }
    
    public User registerAdminUser(String username, String password) {
        if (userDao.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        }
        Admin newUser = new Admin(username, password);
        return userDao.create(newUser);
    }

    public User loginAsVisitor() {
        this.currentUser = new Visitor();
        return this.currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> getAllUsers() { return userDao.findAll(); }
    public void deleteUser(UUID id) { userDao.delete(id); }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser instanceof Admin;
    }
}
