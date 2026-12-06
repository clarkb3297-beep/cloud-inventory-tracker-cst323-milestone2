
package com.gcu.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing inventory item persistence.
 * Extends Spring Data JPA's JpaRepository to provide database
 * operations for inventory records, including creating, retrieving,
 * updating, and deleting items.
 *
 * Uses Item as the entity type and Long as the primary key type.
 */
public interface ItemRepository extends JpaRepository<Item, Long> {
}
