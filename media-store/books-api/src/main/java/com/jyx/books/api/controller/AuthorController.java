package com.jyx.books.api.controller;

import com.jyx.books.api.entity.Author;
import com.jyx.books.api.repository.AuthorRepository;
import com.jyx.books.api.service.AuthorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    @GetMapping
    public ResponseEntity<Page<Author>> getAll(
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction

    ) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(authorService.getAll(pageSize, pageNumber, sortBy, direction));
    }
}
