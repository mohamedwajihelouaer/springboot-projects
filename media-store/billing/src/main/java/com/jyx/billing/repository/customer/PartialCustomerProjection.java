package com.jyx.billing.repository.customer;

import com.jyx.billing.domain.Customer;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "partialXXX", types = {Customer.class})
public interface PartialCustomerProjection {
    // return only the last name and email of a customer as partial view
    String getLastName();
    String getEmail();

    // client calling /customers can add query param projection=parialXXX to return only lastname and Email
    //
}
