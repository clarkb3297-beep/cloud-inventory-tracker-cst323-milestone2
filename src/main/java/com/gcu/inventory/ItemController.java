
package com.gcu.inventory;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles web requests for the Cloud Inventory Tracker.
 * Provides navigation, form validation, and inventory
 * management operations through the business service layer.
 */
@Controller
public class ItemController {

    /** Service responsible for inventory business operations. */
    private final ItemService service;

    /**
     * Initializes the inventory controller.
     *
     * @param service the inventory business service
     */
    public ItemController(ItemService service) {
        this.service = service;
    }

    /**
     * Restricts form binding to permitted inventory fields.
     * Prevents unauthorized modification of the item identifier.
     *
     * @param binder the web data binder
     */
    @InitBinder("item")
    void bind(WebDataBinder binder) {
        binder.setAllowedFields("name", "category", "quantity",
                "unitPrice", "description");
    }

    /**
     * Redirects the home page to the inventory list.
     *
     * @return redirect to the inventory list
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/items";
    }

    /**
     * Displays all inventory items.
     *
     * @param model the model containing inventory records
     * @return the inventory list view
     */
    @GetMapping("/items")
    public String list(Model model) {
        model.addAttribute("items", service.list());
        return "items/list";
    }

    /**
     * Displays the form for creating a new inventory item.
     *
     * @param model the model containing a new item
     * @return the add item view
     */
    @GetMapping("/items/new")
    public String add(Model model) {
        model.addAttribute("item", new Item());
        return "items/add";
    }

    /**
     * Displays the details of a selected inventory item.
     *
     * @param id the unique item identifier
     * @param model the model containing item information
     * @return the item details view
     */
    @GetMapping("/items/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("item", service.get(id));
        return "items/detail";
    }

    /**
     * Displays the form for editing an existing inventory item.
     *
     * @param id the identifier of the item being edited
     * @param model the model containing existing item information
     * @return the edit item view
     */
    @GetMapping("/items/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("item", service.get(id));
        model.addAttribute("itemId", id);
        return "items/edit";
    }

    /**
     * Validates and creates a new inventory item.
     * Returns the add form if validation fails.
     *
     * @param item the submitted inventory item
     * @param errors the form validation results
     * @param flash redirect attributes for status messages
     * @return the add form or redirect to the saved item
     */
    @PostMapping("/items")
    public String create(@Valid @ModelAttribute("item") Item item,
            BindingResult errors, RedirectAttributes flash) {

        if (errors.hasErrors()) {
            return "items/add";
        }

        Item saved = service.create(item);
        flash.addFlashAttribute("message", "Item added successfully.");
        return "redirect:/items/" + saved.getId();
    }

    /**
     * Validates and updates an existing inventory item.
     * Returns the edit form if validation fails.
     *
     * @param id the identifier of the item being updated
     * @param item the submitted inventory information
     * @param errors the form validation results
     * @param model the model used to redisplay the edit form
     * @param flash redirect attributes for status messages
     * @return the edit form or redirect to the updated item
     */
    @PostMapping("/items/{id}")
    public String update(@PathVariable long id,
            @Valid @ModelAttribute("item") Item item,
            BindingResult errors, Model model,
            RedirectAttributes flash) {

        service.get(id);

        if (errors.hasErrors()) {
            model.addAttribute("itemId", id);
            return "items/edit";
        }

        service.update(id, item);
        flash.addFlashAttribute("message", "Item updated successfully.");
        return "redirect:/items/" + id;
    }

    /**
     * Deletes an inventory item and redirects to the inventory list.
     *
     * @param id the identifier of the item being deleted
     * @param flash redirect attributes for status messages
     * @return redirect to the inventory list
     */
    @PostMapping("/items/{id}/delete")
    public String delete(@PathVariable long id,
            RedirectAttributes flash) {

        service.delete(id);
        flash.addFlashAttribute("message", "Item deleted successfully.");
        return "redirect:/items";
    }
}
