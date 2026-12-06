
package com.gcu.inventory;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provides business logic for the Cloud Inventory Tracker.
 * Manages inventory operations and communicates with the
 * repository layer to retrieve and persist inventory records.
 */
@Service
@Transactional(readOnly = true)
public class ItemService {

    /** Repository used to access inventory records. */
    private final ItemRepository repository;

    /**
     * Initializes the inventory service.
     *
     * @param repository repository used for database operations
     */
    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    /**
     * Retrieves all inventory items in descending ID order.
     *
     * @return list of inventory items
     */
    public List<Item> list() {
        return repository.findAll(Sort.by("id").descending());
    }

    /**
     * Retrieves an inventory item by its unique identifier.
     *
     * @param id the inventory item ID
     * @return the requested inventory item
     * @throws ResponseStatusException if the item is not found
     */
    public Item get(long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Item not found"));
    }

    /**
     * Creates and saves a new inventory item.
     * Prevents client-submitted IDs from being used during insertion.
     *
     * @param input the submitted inventory information
     * @return the newly saved inventory item
     */
    @Transactional
    public Item create(Item input) {
        // Never trust a client-submitted ID when inserting.
        Item target = new Item();
        copy(input, target);
        return repository.save(target);
    }

    /**
     * Updates an existing inventory item.
     *
     * @param id the ID of the item being updated
     * @param input the updated inventory information
     */
    @Transactional
    public void update(long id, Item input) {
        Item target = get(id);
        copy(input, target);
        repository.save(target);
    }

    /**
     * Deletes an inventory item from the database.
     *
     * @param id the ID of the item being deleted
     */
    @Transactional
    public void delete(long id) {
        repository.delete(get(id));
    }

    /**
     * Copies permitted inventory fields from one item to another
     * without modifying the target item's unique identifier.
     *
     * @param from the source inventory item
     * @param to the destination inventory item
     */
    private void copy(Item from, Item to) {
        to.setName(from.getName());
        to.setCategory(from.getCategory());
        to.setQuantity(from.getQuantity());
        to.setUnitPrice(from.getUnitPrice());
        to.setDescription(from.getDescription());
    }
}
