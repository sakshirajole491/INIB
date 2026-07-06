package com.onlineexam.controller.admin;

import com.onlineexam.entity.User;
import com.onlineexam.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class UserManagementController {

    private final UserService userService;

    public UserManagementController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String listUsers(Model model,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "page", defaultValue = "0") int page) {
        // For demo, we load all users and perform simple pagination; replace with
        // repository pagination in production
        List<User> users = List.of();
        int pageSize = 10;
        int start = page * pageSize;
        List<User> sub = users.stream().skip(start).limit(pageSize).collect(Collectors.toList());
        Page<User> pageData = new PageImpl<>(sub, PageRequest.of(page, pageSize), users.size());
        model.addAttribute("usersPage", pageData);
        return "admin/users";
    }
}
