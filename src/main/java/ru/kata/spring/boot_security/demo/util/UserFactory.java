package ru.kata.spring.boot_security.demo.util;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.HashSet;
import java.util.Set;

@Component
public class UserFactory {

    private final PasswordEncoder passwordEncoder;

    public UserFactory(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(String username, String password, String email, int age, Set<Role> roles) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setAge(age);

        Set<Role> rolesCopy = new HashSet<>();
        if (roles != null) {
            rolesCopy.addAll(roles);
        }
        user.setRoles(rolesCopy);

        return user;
    }

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}