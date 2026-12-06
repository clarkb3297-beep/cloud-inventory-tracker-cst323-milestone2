
package com.gcu.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Integration tests for the Cloud Inventory Tracker application.
 * Verifies authentication, inventory CRUD operations, validation,
 * database persistence, logging, and security protections.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser
@ExtendWith(OutputCaptureExtension.class)
class InventoryTests {

    /** Simulates HTTP requests for application testing. */
    @Autowired MockMvc mvc;

    /** Provides access to inventory database records. */
    @Autowired ItemRepository repository;

    /** Provides inventory business operations. */
    @Autowired ItemService service;

    /**
     * Clears inventory records before each test.
     */
    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    /**
     * Verifies that inventory access requires authentication.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    @WithAnonymousUser
    void loginIsRequiredForInventory() throws Exception {
        mvc.perform(get("/items"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    /**
     * Creates and saves a sample inventory item for testing.
     *
     * @return the saved sample inventory item
     */
    Item sample() {
        Item i = new Item();
        i.setName("Notebook");
        i.setCategory("Office");
        i.setQuantity(3);
        i.setUnitPrice(new BigDecimal("4.50"));
        return service.create(i);
    }

    /**
     * Verifies the empty inventory list and home page redirect.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    void emptyListAndHome() throws Exception {
        mvc.perform(get("/"))
            .andExpect(redirectedUrl("/items"));

        mvc.perform(get("/items"))
            .andExpect(status().isOk())
            .andExpect(content().string(
                containsString("Your inventory is empty")));
    }

    /**
     * Verifies that all four inventory pages render correctly.
     *
     * @throws Exception if an HTTP request fails
     */
    @Test
    void allFourPagesRender() throws Exception {
        Item i = sample();

        for (String path : new String[]{
                "/items",
                "/items/new",
                "/items/" + i.getId(),
                "/items/" + i.getId() + "/edit"}) {

            mvc.perform(get(path))
                .andExpect(status().isOk());
        }
    }

    /**
     * Verifies the complete create, read, update, and delete workflow.
     *
     * @throws Exception if an HTTP request fails
     */
    @Test
    void createReadUpdateDelete() throws Exception {
        mvc.perform(post("/items").with(csrf())
                .param("name", "Mouse")
                .param("category", "Electronics")
                .param("quantity", "2")
                .param("unitPrice", "12.99"))
            .andExpect(status().is3xxRedirection());

        Item i = repository.findAll().get(0);

        mvc.perform(get("/items/" + i.getId()))
            .andExpect(content().string(containsString("Mouse")));

        mvc.perform(post("/items/" + i.getId()).with(csrf())
                .param("name", "Mouse updated")
                .param("category", "Electronics")
                .param("quantity", "5")
                .param("unitPrice", "14.99"))
            .andExpect(redirectedUrl("/items/" + i.getId()));

        assertThat(repository.findById(i.getId())
                .orElseThrow().getQuantity()).isEqualTo(5);

        mvc.perform(post("/items/" + i.getId() + "/delete")
                .with(csrf()))
            .andExpect(redirectedUrl("/items"));

        assertThat(repository.count()).isZero();
    }

    /**
     * Verifies that invalid inventory information is rejected.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    void invalidInputIsRejected() throws Exception {
        mvc.perform(post("/items").with(csrf())
                .param("name", " ")
                .param("category", "Office")
                .param("quantity", "-1")
                .param("unitPrice", "-2.001"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors(
                "item", "name", "quantity", "unitPrice"));

        assertThat(repository.count()).isZero();
    }

    /**
     * Verifies that invalid updates preserve existing database records.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    void invalidUpdateKeepsStoredData() throws Exception {
        Item i = sample();

        mvc.perform(post("/items/" + i.getId()).with(csrf())
                .param("name", "Notebook")
                .param("category", "Office")
                .param("quantity", "abc")
                .param("unitPrice", "4.50"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors(
                "item", "quantity"));

        assertThat(service.get(i.getId()).getQuantity())
            .isEqualTo(3);
    }

    /**
     * Verifies operation logging across application layers
     * without exposing submitted form values.
     *
     * @param output captured application logging output
     * @throws Exception if the HTTP request fails
     */
    @Test
    void logsInventoryOperationsWithoutFormValues(
            CapturedOutput output) throws Exception {

        mvc.perform(post("/items").with(csrf())
                .param("name", "synthetic-private-item")
                .param("category", "Office")
                .param("quantity", "1")
                .param("unitPrice", "4.50"))
            .andExpect(status().is3xxRedirection());

        assertThat(output.getOut())
            .contains(
                "event=operation.start component=ItemController method=create",
                "event=operation.start component=ItemService method=create",
                "event=operation.start component=ItemRepository method=save",
                "event=operation.finish component=ItemController method=create outcome=success",
                "event=operation.finish component=ItemService method=create outcome=success",
                "event=operation.finish component=ItemRepository method=save outcome=success")
            .doesNotContain("synthetic-private-item");
    }

    /**
     * Verifies that missing inventory records return HTTP 404
     * and that failed operations are recorded in application logs.
     *
     * @param output captured application logging output
     * @throws Exception if an HTTP request fails
     */
    @Test
    void missingRecordReturns404(
            CapturedOutput output) throws Exception {

        mvc.perform(get("/items/999999"))
            .andExpect(status().isNotFound());

        mvc.perform(post("/items/999999/delete").with(csrf()))
            .andExpect(status().isNotFound());

        assertThat(output.getOut()).contains(
            "event=operation.finish component=ItemService method=get outcome=failure error_type=ResponseStatusException",
            "event=operation.finish component=ItemController method=detail outcome=failure error_type=ResponseStatusException");
    }

    /**
     * Verifies that CSRF protection prevents unauthorized
     * inventory write operations.
     *
     * @throws Exception if an HTTP request fails
     */
    @Test
    void csrfRequiredForWrites() throws Exception {
        mvc.perform(post("/items"))
            .andExpect(status().isForbidden());

        Item i = sample();

        mvc.perform(post("/items/" + i.getId() + "/delete"))
            .andExpect(status().isForbidden());

        assertThat(repository.count()).isEqualTo(1);
    }

    /**
     * Verifies that HTML content is escaped when displayed,
     * protecting the application against script injection.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    void htmlIsEscaped() throws Exception {
        Item i = sample();
        i.setName("<script>alert(1)</script>");
        repository.save(i);

        mvc.perform(get("/items/" + i.getId()))
            .andExpect(content().string(
                containsString("&lt;script&gt;")));
    }

    /**
     * Verifies that client-submitted item identifiers cannot
     * overwrite existing inventory records during creation.
     *
     * @throws Exception if the HTTP request fails
     */
    @Test
    void submittedIdDoesNotOverwrite() throws Exception {
        Item i = sample();

        mvc.perform(post("/items").with(csrf())
                .param("id", i.getId().toString())
                .param("name", "New")
                .param("category", "Office")
                .param("quantity", "0")
                .param("unitPrice", "0.00"))
            .andExpect(status().is3xxRedirection());

        assertThat(repository.count()).isEqualTo(2);

        assertThat(service.get(i.getId()).getName())
            .isEqualTo("Notebook");
    }
}
