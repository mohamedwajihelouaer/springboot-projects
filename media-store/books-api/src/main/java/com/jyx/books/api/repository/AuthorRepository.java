package com.jyx.books.api.repository;

import com.jyx.books.api.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Pagination use Pageable argument for custom methods

    // JPQL and Native Queries
}
