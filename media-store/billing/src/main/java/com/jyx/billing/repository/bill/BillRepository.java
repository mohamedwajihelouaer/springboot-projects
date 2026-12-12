package com.jyx.billing.repository.bill;

import com.jyx.billing.domain.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;

@RepositoryRestResource(collectionResourceRel = "bills", path = "bills")
public interface BillRepository extends JpaRepository<Bill, Long> {

    // bills/search/findByInvoiceNumber?invoiceNumber=INV-2026-0001
    Optional<Bill> findByInvoiceNumber(@Param("invoiceNumber") String invoiceNumber);
}
