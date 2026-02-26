package ru.kata.spring.boot_security.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;
import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserFactory userFactory;

    @Autowired
    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           UserFactory userFactory) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userFactory = userFactory;
    }

    @PostConstruct
    @Transactional
    public void init() {
        initRoles();
        initTestUsers();
    }

    private void initRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role("ROLE_USER"));
            roleRepository.save(new Role("ROLE_ADMIN"));
        }
    }

    private void initTestUsers() {
        Role userRole = roleRepository.findByName("ROLE_USER").orElse(null);
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElse(null);

        boolean adminExistsByUsername = userRepository.findByUsername("admin") != null;
        boolean adminExistsByEmail = userRepository.findAll().stream()
                .anyMatch(u -> "admin@mail.ru".equals(u.getEmail()));

        if (!adminExistsByUsername && !adminExistsByEmail) {
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            adminRoles.add(userRole);
            User admin = userFactory.createUser("admin", "admin", "admin@mail.ru", 30, adminRoles);
            userRepository.save(admin);
        }

        boolean userExistsByUsername = userRepository.findByUsername("user") != null;
        boolean userExistsByEmail = userRepository.findAll().stream()
                .anyMatch(u -> "user@mail.ru".equals(u.getEmail()));

        if (!userExistsByUsername && !userExistsByEmail) {
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(userRole);
            User user = userFactory.createUser("user", "user", "user@mail.ru", 25, userRoles);
            userRepository.save(user);
        }
    }
}