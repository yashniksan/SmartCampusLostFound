package com.campus.lostfound.dao;

import com.campus.lostfound.exception.DatabaseException;
import com.campus.lostfound.model.User;

import java.util.ArrayList;

public interface UserDAO {
    User authenticate(String username, String password) throws DatabaseException;

    boolean registerUser(User user) throws DatabaseException;

    boolean usernameOrEmailExists(String username, String email) throws DatabaseException;

    ArrayList<User> getAllUsers() throws DatabaseException;

    boolean deleteUser(int userId) throws DatabaseException;
}
