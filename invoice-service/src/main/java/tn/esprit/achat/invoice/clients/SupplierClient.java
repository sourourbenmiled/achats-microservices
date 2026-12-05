package tn.esprit.achat.invoice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.achat.invoice.dto.SupplierDto;

@FeignClient(name = "supplier-service")
public interface SupplierClient {

    @GetMapping("/suppliers/{id}")
    SupplierDto getSupplier(@PathVariable("id") Long id);
}
