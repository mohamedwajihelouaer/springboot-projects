package com.jyx.billing.domain;

import jakarta.persistence.*;
import lombok.Getter;

/**
 * Base class of every domain entity: generated surrogate key and optimistic locking.
 * Subclasses only declare their own business fields and relationships.
 */
@Getter
@MappedSuperclass
public abstract class AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;
}
