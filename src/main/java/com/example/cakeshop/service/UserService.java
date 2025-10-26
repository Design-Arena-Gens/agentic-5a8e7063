package com.example.cakeshop.service;

import com.example.cakeshop.dto.RegistrationForm;
import com.example.cakeshop.model.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    User registerCustomer(RegistrationForm form);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    User save(User user);
}
