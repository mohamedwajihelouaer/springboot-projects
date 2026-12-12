package com.jyx.billing.repository.customer;

import com.jyx.billing.domain.Customer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "fullCustomerName", types =  Customer.class)
public interface FullCustomerNameProjection {

    // endpoint /cutomer?projection=fullCustomerName
    @Value("#{target.firstName} #{target.lastName}")
    String getCustomerFullName();

}
