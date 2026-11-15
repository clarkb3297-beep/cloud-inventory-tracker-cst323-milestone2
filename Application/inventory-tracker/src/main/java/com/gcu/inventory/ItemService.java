package com.gcu.inventory;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ItemService {
    private static final Logger log = LoggerFactory.getLogger(ItemService.class);
    private final ItemRepository repository;
    public ItemService(ItemRepository repository) { this.repository = repository; }
    public List<Item> list() {
        log.debug("list: reading inventory");
        return repository.findAll(Sort.by("id").descending());
    }
    public Item get(long id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("get: item not found id={}", id);
            return new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
        });
    }
    @Transactional
    public Item create(Item input) {
        // Never trust a client-submitted ID when inserting.
        Item target = new Item();
        copy(input, target);
        Item saved = repository.save(target);
        log.info("create: item created id={}", saved.getId());
        return saved;
    }
    @Transactional
    public void update(long id, Item input) {
        Item target = get(id);
        copy(input, target);
        repository.save(target);
        log.info("update: item updated id={}", id);
    }
    @Transactional
    public void delete(long id) {
        repository.delete(get(id));
        log.info("delete: item deleted id={}", id);
    }
    private void copy(Item from, Item to) {
        to.setName(from.getName()); to.setCategory(from.getCategory());
        to.setQuantity(from.getQuantity()); to.setUnitPrice(from.getUnitPrice());
        to.setDescription(from.getDescription());
    }
}
