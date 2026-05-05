package com.example.model.dao;



import com.example.model.User;
import java.util.List;

public interface UserDAO     {
    User insert(User user);
    User findById(String id);
    User findByName(String name);
    List<User> findAll();
    List<User> findAllSorted(String sortBy, boolean ascending);
    long count();
    long updateActiveAll(boolean active);
    boolean delete(String id);
    boolean update(User user);
}

