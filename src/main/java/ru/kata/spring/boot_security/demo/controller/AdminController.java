package ru.kata.spring.boot_security.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    @Autowired
    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("users", userService.getAll());
        return "admin";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", roleService.getAll());
        return "user-form";
    }

    @PostMapping("/add")
    public String addUser(@ModelAttribute("user") User user,
                          @RequestParam(value = "roles", required = false) Long[] roleIds,
                          RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== Adding user ===");
            System.out.println("Username: " + user.getUsername());
            System.out.println("Password: " + user.getPassword());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Age: " + user.getAge());
            System.out.println("Role IDs: " + Arrays.toString(roleIds));

            Set<Role> roleSet = new HashSet<>();
            if (roleIds != null) {
                for (Long roleId : roleIds) {
                    Role role = roleService.getById(roleId);
                    if (role != null) {
                        roleSet.add(role);
                    }
                }
            }

            if (roleSet.isEmpty()) {
                roleSet = roleService.getDefaultRoles();
            }

            user.setRoles(roleSet);
            userService.add(user);
            redirectAttributes.addFlashAttribute("success", "User added successfully!");
            return "redirect:/admin";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/admin/add";
        }
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model) {
        try {
            User user = userService.getById(id);
            if (user == null) {
                return "redirect:/admin";
            }
            model.addAttribute("user", user);
            model.addAttribute("roles", roleService.getAll());
            return "user-form";
        } catch (Exception e) {
            return "redirect:/admin";
        }
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute("user") User user,
                             @RequestParam(value = "roles", required = false) Long[] roleIds,
                             RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== Updating user ===");
            System.out.println("User ID: " + user.getId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Age: " + user.getAge());
            System.out.println("Role IDs: " + Arrays.toString(roleIds));

            Set<Role> roleSet = new HashSet<>();
            if (roleIds != null && roleIds.length > 0) {
                for (Long roleId : roleIds) {
                    Role role = roleService.getById(roleId);
                    if (role != null) {
                        roleSet.add(role);
                        System.out.println("Added role: " + role.getName() + " (ID: " + role.getId() + ")");
                    }
                }
            }

            if (roleSet.isEmpty()) {
                System.out.println("No roles selected, using existing roles or default");
            }

            user.setRoles(roleSet);
            userService.update(user);
            redirectAttributes.addFlashAttribute("success", "User updated successfully!");
            return "redirect:/admin";
        } catch (Exception e) {
            System.err.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/admin/edit?id=" + user.getId();
        }
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    private Set<Role> getRolesFromRequest(String[] roles) {
        Set<Role> roleSet = new HashSet<>();
        if (roles != null) {
            for (String roleName : roles) {
                System.out.println("Processing role: " + roleName);
                Role role = roleService.findByName(roleName);
                if (role != null) {
                    roleSet.add(role);
                }
            }
        }

        if (roleSet.isEmpty()) {
            roleSet = roleService.getDefaultRoles();
        }

        return roleSet;
    }
}