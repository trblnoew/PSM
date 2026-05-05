package com.example.psm.controller;

import com.example.psm.dto.TodoDto;
import com.example.psm.service.TodoService;
import com.example.psm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/priority")
@RequiredArgsConstructor
public class PriorityController {

    private final TodoService todoService;
    private final UserService userService;

    @GetMapping
    public String index(Authentication auth, Model model) {
        String username = auth.getName();
        List<TodoDto.Response> todos = todoService.findAllByUsername(username)
                .stream().filter(t -> !t.completed()).toList();

        model.addAttribute("todos", todos);
        model.addAttribute("aiDirty", userService.findByUsername(username).isAiDirty());
        return "priority/index";
    }
}
