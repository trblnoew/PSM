package com.example.psm.controller;

import com.example.psm.domain.Priority;
import com.example.psm.dto.TodoDto;
import com.example.psm.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final TodoService todoService;

    @GetMapping("/")
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails != null) {
            List<TodoDto.Response> todos = todoService.findAllByUsername(userDetails.getUsername());
            model.addAttribute("todos",            todos);
            model.addAttribute("totalCount",       todos.size());
            model.addAttribute("completedCount",   todos.stream().filter(TodoDto.Response::completed).count());
            model.addAttribute("inProgressCount",  todos.stream().filter(t -> !t.completed()).count());
            model.addAttribute("urgentCount",      todos.stream()
                    .filter(t -> t.priority() == Priority.IMPORTANT_URGENT && !t.completed()).count());
            model.addAttribute("importantCount",   todos.stream()
                    .filter(t -> t.priority() == Priority.IMPORTANT && !t.completed()).count());
            model.addAttribute("urgentOnlyCount",  todos.stream()
                    .filter(t -> t.priority() == Priority.URGENT && !t.completed()).count());
            model.addAttribute("noneCount",        todos.stream()
                    .filter(t -> t.priority() == Priority.NONE).count());
        }
        return "index";
    }
}
