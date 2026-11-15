package com.gcu.inventory;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ItemController {
    private final ItemService service;
    public ItemController(ItemService service) { this.service = service; }
    @InitBinder("item")
    void bind(WebDataBinder binder) {
        binder.setAllowedFields("name", "category", "quantity", "unitPrice", "description");
    }
    @GetMapping("/") public String home() { return "redirect:/items"; }
    @GetMapping("/items") public String list(Model model) {
        model.addAttribute("items", service.list()); return "items/list";
    }
    @GetMapping("/items/new") public String add(Model model) {
        model.addAttribute("item", new Item()); return "items/add";
    }
    @GetMapping("/items/{id}") public String detail(@PathVariable long id, Model model) {
        model.addAttribute("item", service.get(id)); return "items/detail";
    }
    @GetMapping("/items/{id}/edit") public String edit(@PathVariable long id, Model model) {
        model.addAttribute("item", service.get(id)); model.addAttribute("itemId", id);
        return "items/edit";
    }
    @PostMapping("/items") public String create(@Valid @ModelAttribute("item") Item item,
            BindingResult errors, RedirectAttributes flash) {
        if (errors.hasErrors()) return "items/add";
        Item saved = service.create(item);
        flash.addFlashAttribute("message", "Item added successfully.");
        return "redirect:/items/" + saved.getId();
    }
    @PostMapping("/items/{id}") public String update(@PathVariable long id,
            @Valid @ModelAttribute("item") Item item, BindingResult errors, Model model,
            RedirectAttributes flash) {
        service.get(id);
        if (errors.hasErrors()) { model.addAttribute("itemId", id); return "items/edit"; }
        service.update(id, item);
        flash.addFlashAttribute("message", "Item updated successfully.");
        return "redirect:/items/" + id;
    }
    @PostMapping("/items/{id}/delete") public String delete(@PathVariable long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Item deleted successfully.");
        return "redirect:/items";
    }
}
