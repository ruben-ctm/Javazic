package com.musicapp.dao.memory;

import com.musicapp.dao.Dao;
import com.musicapp.model.entity.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserDaoInMemory implements Dao<User, UUID> {
    private List<User> users;
    
    public UserDaoInMemory(List<User> users) {
        this.users = users;
    }

    @Override
    public User create(User entity) {
        users.add(entity);
        return entity;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst();
    }
    
    public Optional<User> findByUsername(String username) {
        return users.stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public User update(User entity) {
        findById(entity.getId()).ifPresent(u -> {
            u.setUsername(entity.getUsername());
            u.setPassword(entity.getPassword());
        });
        return entity;
    }

    @Override
    public void delete(UUID id) {
        users.removeIf(u -> u.getId().equals(id));
    }
}
