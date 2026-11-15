package com.gcu.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @WithMockUser
class InventoryTests {
    @Autowired MockMvc mvc;
    @Autowired ItemRepository repository;
    @Autowired ItemService service;
    @BeforeEach void clear() { repository.deleteAll(); }
    @Test @WithAnonymousUser void loginIsRequiredForInventory() throws Exception {
        mvc.perform(get("/items")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
    }
    Item sample() {
        Item i = new Item(); i.setName("Notebook"); i.setCategory("Office");
        i.setQuantity(3); i.setUnitPrice(new BigDecimal("4.50")); return service.create(i);
    }
    @Test void emptyListAndHome() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/items"));
        mvc.perform(get("/items")).andExpect(status().isOk()).andExpect(content().string(containsString("Your inventory is empty")));
    }
    @Test void allFourPagesRender() throws Exception {
        Item i = sample();
        for (String path : new String[]{"/items", "/items/new", "/items/"+i.getId(), "/items/"+i.getId()+"/edit"})
            mvc.perform(get(path)).andExpect(status().isOk());
    }
    @Test void createReadUpdateDelete() throws Exception {
        mvc.perform(post("/items").with(csrf()).param("name","Mouse").param("category","Electronics").param("quantity","2").param("unitPrice","12.99"))
            .andExpect(status().is3xxRedirection());
        Item i = repository.findAll().get(0);
        mvc.perform(get("/items/"+i.getId())).andExpect(content().string(containsString("Mouse")));
        mvc.perform(post("/items/"+i.getId()).with(csrf()).param("name","Mouse updated").param("category","Electronics").param("quantity","5").param("unitPrice","14.99"))
            .andExpect(redirectedUrl("/items/"+i.getId()));
        assertThat(repository.findById(i.getId()).orElseThrow().getQuantity()).isEqualTo(5);
        mvc.perform(post("/items/"+i.getId()+"/delete").with(csrf())).andExpect(redirectedUrl("/items"));
        assertThat(repository.count()).isZero();
    }
    @Test void invalidInputIsRejected() throws Exception {
        mvc.perform(post("/items").with(csrf()).param("name"," ").param("category","Office").param("quantity","-1").param("unitPrice","-2.001"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("item","name","quantity","unitPrice"));
        assertThat(repository.count()).isZero();
    }
    @Test void invalidUpdateKeepsStoredData() throws Exception {
        Item i = sample();
        mvc.perform(post("/items/"+i.getId()).with(csrf()).param("name","Notebook").param("category","Office").param("quantity","abc").param("unitPrice","4.50"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("item","quantity"));
        assertThat(service.get(i.getId()).getQuantity()).isEqualTo(3);
    }
    @Test void missingRecordReturns404() throws Exception {
        mvc.perform(get("/items/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/items/999999/delete").with(csrf())).andExpect(status().isNotFound());
    }
    @Test void csrfRequiredForWrites() throws Exception {
        mvc.perform(post("/items")).andExpect(status().isForbidden());
        Item i = sample();
        mvc.perform(post("/items/"+i.getId()+"/delete")).andExpect(status().isForbidden());
        assertThat(repository.count()).isEqualTo(1);
    }
    @Test void htmlIsEscaped() throws Exception {
        Item i = sample(); i.setName("<script>alert(1)</script>"); repository.save(i);
        mvc.perform(get("/items/"+i.getId())).andExpect(content().string(containsString("&lt;script&gt;")));
    }
    @Test void submittedIdDoesNotOverwrite() throws Exception {
        Item i = sample();
        mvc.perform(post("/items").with(csrf()).param("id",i.getId().toString()).param("name","New").param("category","Office").param("quantity","0").param("unitPrice","0.00"))
            .andExpect(status().is3xxRedirection());
        assertThat(repository.count()).isEqualTo(2);
        assertThat(service.get(i.getId()).getName()).isEqualTo("Notebook");
    }
}
