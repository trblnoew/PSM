package com.example.psm.controller;

import com.example.psm.domain.Priority;
import com.example.psm.dto.TodoDto;
import com.example.psm.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/todo")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("todos", todoService.findAllByUsername(userDetails.getUsername()));
        return "todo/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("priorities", Priority.values());
        return "todo/form";
    }

    @PostMapping
    public String create(@ModelAttribute TodoDto.CreateRequest request,
                         @AuthenticationPrincipal UserDetails userDetails) {
        todoService.create(request, userDetails.getUsername());
        return "redirect:/todo";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model) {
        model.addAttribute("todo", todoService.findById(id, userDetails.getUsername()));
        return "todo/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        model.addAttribute("todo", todoService.findById(id, userDetails.getUsername()));
        model.addAttribute("priorities", Priority.values());
        return "todo/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @ModelAttribute TodoDto.UpdateRequest request,
                         @AuthenticationPrincipal UserDetails userDetails) {
        todoService.update(id, request, userDetails.getUsername());
        return "redirect:/todo/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails) {
        todoService.delete(id, userDetails.getUsername());
        return "redirect:/todo";
    }
}
