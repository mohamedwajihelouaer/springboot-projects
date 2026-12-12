package com.jyx.billing.repository.customer;

import com.jyx.billing.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

// to apply an excerpt use @RepositoryRestResource(exerptProjection=NameOfTheInterfaceWithProjection.class)
// example
// to apply an excerpt use @RepositoryRestResource(exerptProjection=FullCustomerNameProjection.class)
@RepositoryRestResource(collectionResourceRel = "customers", path = "customers")
public interface CustomerRepository extends JpaRepository<Customer, Long> {
     // customers/search/findByLastName?lastName=Smith
     List<Customer> findByLastName(@Param("lastName") String lastName);

     @RestResource(path = "byLastName", rel = "byLastName")
     List<Customer> findByFirstName(@Param("firstName") String firstName);
}
