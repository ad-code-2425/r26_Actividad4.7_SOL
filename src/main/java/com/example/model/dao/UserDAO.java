package com.example.model.dao;



import com.example.model.User;
import java.util.List;

public interface UserDAO     {
    User insert(User user);
    User findById(String id);
    List<User> findAll();
    boolean delete(String id);
    boolean update(User user);
}

