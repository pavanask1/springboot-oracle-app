package com.demo.app.controller;

import com.demo.app.entity.Employee;
import com.demo.app.service.EmployeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
@RequestMapping("/employees")
public class EmployeeViewController {

    private final EmployeeService service;

    public EmployeeViewController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model, @RequestParam(required = false) String search) {
        if (search != null && !search.trim().isEmpty()) {
            model.addAttribute("employees", service.searchByName(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("employees", service.findAll());
        }
        return "employee/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("pageTitle", "Add Employee");
        return "employee/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", service.findById(id));
        model.addAttribute("pageTitle", "Edit Employee");
        return "employee/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Employee employee, BindingResult result,
                       Model model, RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", employee.getId() == null ? "Add Employee" : "Edit Employee");
            return "employee/form";
        }
        try {
            if (employee.getId() == null) {
                service.save(employee);
                redirectAttrs.addFlashAttribute("success", "Employee added successfully!");
            } else {
                service.update(employee.getId(), employee);
                redirectAttrs.addFlashAttribute("success", "Employee updated successfully!");
            }
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("pageTitle", employee.getId() == null ? "Add Employee" : "Edit Employee");
            return "employee/form";
        }
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        service.delete(id);
        redirectAttrs.addFlashAttribute("success", "Employee deleted successfully!");
        return "redirect:/employees";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("employee", service.findById(id));
        return "employee/view";
    }
}
