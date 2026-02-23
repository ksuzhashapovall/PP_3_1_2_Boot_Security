package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void add(User user) {
        try {
            System.out.println("=== Adding new user ===");
            System.out.println("Username: " + user.getUsername());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Age: " + user.getAge());
            if (userRepository.findByUsername(user.getUsername()) != null) {
                throw new RuntimeException("Пользователь с именем " + user.getUsername() + " уже существует!");
            }

            Set<Role> managedRoles = new HashSet<>();
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                for (Role role : user.getRoles()) {
                    Role managedRole = roleRepository.findByName(role.getName());
                    if (managedRole != null) {
                        managedRoles.add(managedRole);
                        System.out.println("Роль найдена: " + managedRole.getName());
                    } else {
                        System.out.println("Роль не найдена: " + role.getName());
                    }
                }
            } else {
                Role defaultRole = roleRepository.findByName("ROLE_USER");
                if (defaultRole != null) {
                    managedRoles.add(defaultRole);
                    System.out.println("Добавлена роль по умолчанию: ROLE_USER");
                }
            }

            user.setRoles(managedRoles);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User savedUser = userRepository.save(user);
            System.out.println("Пользователь успешно сохранен с ID: " + savedUser.getId());

        } catch (Exception e) {
            System.err.println("Ошибка при сохранении пользователя: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public void update(User user) {
        try {
            System.out.println("=== Updating user with ID: " + user.getId() + " ===");

            User existingUser = userRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден с id: " + user.getId()));

            System.out.println("Existing user: " + existingUser.getUsername());
            System.out.println("Existing roles: " + existingUser.getRoles());
            System.out.println("New roles to set: " + user.getRoles());

            User userWithSameUsername = userRepository.findByUsername(user.getUsername());
            if (userWithSameUsername != null && !userWithSameUsername.getId().equals(user.getId())) {
                throw new RuntimeException("Имя пользователя " + user.getUsername() + " уже занято!");
            }

            existingUser.setUsername(user.getUsername());
            existingUser.setEmail(user.getEmail());
            existingUser.setAge(user.getAge());

            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
                System.out.println("Password updated");
            }

            Set<Role> managedRoles = new HashSet<>();
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                for (Role role : user.getRoles()) {
                    Role managedRole = roleRepository.findById(role.getId())
                            .orElse(null);
                    if (managedRole != null) {
                        managedRoles.add(managedRole);
                        System.out.println("Role found and added: " + managedRole.getName() + " (ID: " + managedRole.getId() + ")");
                    }
                }
            }

            if (managedRoles.isEmpty()) {
                System.out.println("No roles selected, keeping existing roles or adding default");
                managedRoles = existingUser.getRoles();
            }

            existingUser.getRoles().clear();
            existingUser.getRoles().addAll(managedRoles);

            System.out.println("Final roles after update: " + existingUser.getRoles());

            User updatedUser = userRepository.save(existingUser);
            System.out.println("User updated successfully");

        } catch (Exception e) {
            System.err.println("ERROR in update method: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        try {
            System.out.println("=== Deleting user with ID: " + id + " ===");

            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден с id: " + id));

            userRepository.delete(user);
            System.out.println("Пользователь успешно удален");

        } catch (Exception e) {
            System.err.println("Ошибка при удалении пользователя: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        try {
            System.out.println("=== Getting user by ID: " + id + " ===");

            User user = userRepository.findById(id).orElse(null);
            if (user != null) {
                user.getRoles().size();
                System.out.println("User found: " + user.getUsername());
                System.out.println("Roles: " + user.getRoles());
            } else {
                System.out.println("User not found with ID: " + id);
            }
            return user;

        } catch (Exception e) {
            System.err.println("Ошибка при получении пользователя: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        try {
            System.out.println("=== Finding user by username: " + username + " ===");

            User user = userRepository.findByUsername(username);
            if (user != null) {
                user.getRoles().size();
                System.out.println("User found: " + user.getUsername());
                System.out.println("Roles: " + user.getRoles());
            } else {
                System.out.println("User not found with username: " + username);
            }
            return user;

        } catch (Exception e) {
            System.err.println("Ошибка при поиске пользователя: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAll() {
        try {
            System.out.println("=== Getting all users ===");

            List<User> users = userRepository.findAll();

            for (User user : users) {
                user.getRoles().size();
            }

            System.out.println("Found " + users.size() + " users");
            return users;

        } catch (Exception e) {
            System.err.println("Ошибка при получении списка пользователей: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            System.out.println("=== Loading user by username for authentication: " + username + " ===");

            User user = userRepository.findByUsername(username);
            if (user == null) {
                System.out.println("User not found: " + username);
                throw new UsernameNotFoundException("Пользователь не найден: " + username);
            }

            user.getRoles().size();

            System.out.println("User loaded successfully: " + user.getUsername());
            System.out.println("Roles: " + user.getRoles());

            return user;

        } catch (Exception e) {
            System.err.println("Ошибка при загрузке пользователя: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}