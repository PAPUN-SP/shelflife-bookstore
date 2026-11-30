package com.example.bookstore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookStoreApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void homePageRendersWithSeededBooks() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Effective Java")));
    }

    @Test
    void searchFiltersBooks() throws Exception {
        mvc.perform(get("/").param("q", "kleppmann"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Designing Data-Intensive Applications")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Clean Code"))));
    }

    @Test
    void loginAndRegisterPagesRender() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void cartRequiresLogin() throws Exception {
        mvc.perform(get("/cart")).andExpect(status().is3xxRedirection());
    }

    @Test
    void adminAreaIsHiddenFromAnonymousVisitors() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "USER")
    void adminAreaIsForbiddenForCustomers() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
    }
}
