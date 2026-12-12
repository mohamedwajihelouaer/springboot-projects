package com.jyx.books.api.service;

import com.jyx.books.api.entity.Author;
import com.jyx.books.api.repository.AuthorRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int DEFAULT_PAGE_NUMBER = 0;

    public Page<Author> getAll(Integer pageNumber, Integer pageSize, String sortBy, String direction) {


        PageRequest pageRequest = buildPageRequest(pageNumber, pageSize, sortBy, direction);

        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);


        return authorRepository.findAll(pageable);
    }


    public PageRequest buildPageRequest(Integer pageNumber, Integer pageSize, String sortBy, String direction) {
        int queryPageNumber;
        int queryPageSize;

        if (pageNumber != null && pageNumber > 0) {
            queryPageNumber = pageNumber - 1;
        } else {
            queryPageNumber = DEFAULT_PAGE_NUMBER;
        }

        queryPageSize = Objects.requireNonNullElse(pageSize, DEFAULT_PAGE_SIZE);

        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(Sort.Order.desc(sortBy)) :
                Sort.by(Sort.Order.asc(sortBy));

        return PageRequest.of(queryPageNumber, queryPageSize, sort);
    }

}
