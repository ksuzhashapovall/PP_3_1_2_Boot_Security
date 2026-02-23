package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;
import ru.kata.spring.boot_security.demo.util.UserFactory;
import javax.annotation.PostConstruct;
import java.util.*;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserFactory userFactory;

    @Autowired
    public RoleServiceImpl(RoleRepository roleRepository,
                           UserRepository userRepository,
                           UserFactory userFactory) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userFactory = userFactory;
    }

    @PostConstruct
    @Transactional
    public void initData() {
        System.out.println("=== Starting data initialization ===");
        initRoles();
        initTestUsers();
        System.out.println("=== Data initialization completed ===");
    }

    @Transactional
    public void initRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role("ROLE_USER"));
            roleRepository.save(new Role("ROLE_ADMIN"));
        }
    }

    @Transactional
    public void initTestUsers() {
        Role userRole = roleRepository.findByName("ROLE_USER");
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");

        if (userRole == null || adminRole == null) {
            System.err.println("ERROR: Roles not found!");
            return;
        }

        if (userRepository.findByUsername("admin") == null) {
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            adminRoles.add(userRole);

            User admin = userFactory.createUser(
                    "admin", "admin", "admin@mail.ru", 30, adminRoles
            );
            userRepository.save(admin);
            System.out.println("Admin created");
        }

        if (userRepository.findByUsername("user") == null) {
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(userRole);

            User user = userFactory.createUser(
                    "user", "user", "user@mail.ru", 25, userRoles
            );
            userRepository.save(user);
            System.out.println("User created");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Role getById(Long id) {
        return roleRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAll() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Role> getDefaultRoles() {
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("ROLE_USER");
        if (userRole != null) {
            roles.add(userRole);
        }
        return roles;
    }
}