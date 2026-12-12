package com.jyx.books.api.controller;

import com.jyx.books.api.repository.AuthorRepository;
import com.jyx.books.api.service.AuthorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.core.Is.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

;

@WebMvcTest(AuthorController.class)
@ExtendWith(MockitoExtension.class)
class AuthorControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    AuthorService authorService;

    @Test
    void testGetAllAuthorsWithPagination() throws Exception {

        mockMvc.perform(get("/api/v1/authors")
                        .queryParam("pageSize", "10")
                        .queryParam("pageNumber", "0")
                        .queryParam("sortBy", "someField")
                        .queryParam("direction", "asas")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(10)));

    }

}