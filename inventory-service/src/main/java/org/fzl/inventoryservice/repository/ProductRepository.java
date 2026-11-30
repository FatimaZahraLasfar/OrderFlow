package org.fzl.inventoryservice.repository;

import org.fzl.inventoryservice.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {}