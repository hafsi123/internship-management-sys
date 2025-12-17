package com.university.sujet3spring.controller;

import com.university.sujet3spring.dto.DefenseDto;
import com.university.sujet3spring.service.DefenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/defenses")
public class DefenseController {

    private final DefenseService defenseService;

    public DefenseController(DefenseService defenseService) {
        this.defenseService = defenseService;
    }

    @GetMapping("/schedule")
    public String scheduleForm(@RequestParam Long projectId, Model model) {
        DefenseDto defenseDto = new DefenseDto();
        defenseDto.setProjectId(projectId);
        model.addAttribute("defenseDto", defenseDto);
        return "defense/form";
    }

    @PostMapping("/schedule")
    public String scheduleDefense(@ModelAttribute DefenseDto defenseDto) {
        defenseService.scheduleDefense(defenseDto);
        return "redirect:/admin/dashboard";
    }
}
