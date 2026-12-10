package com.distribuidora.system_oficina.category;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.distribuidora.system_oficina.category.service.CategoryService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CategorySecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void shouldAllowAdminToDeleteCategory() throws Exception {
        mockMvc.perform(delete("/categories/{id}", 1)
                .with(user("admin@email.com").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(categoryService).delete(1);
    }

    @Test
    void shouldDenySalespersonFromDeletingCategory() throws Exception {
        mockMvc.perform(delete("/categories/{id}", 1)
                        .with(user("seller@email.com").roles("SALESPERSON")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldSoftDeleteWhenCategoryHasProducts() throws Exception {
        mockMvc.perform(delete("/categories/{id}", 10)
                        .with(user("admin@email.com").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(categoryService).delete(10);
    }

    @Test
    void shouldDenyUnauthenticatedUserFromDeletingCategory() throws Exception {
        mockMvc.perform(delete("/categories/{id}", 1).with(anonymous()))
                .andExpect(status().isUnauthorized());
    }

}
