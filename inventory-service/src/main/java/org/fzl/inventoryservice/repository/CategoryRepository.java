package org.fzl.inventoryservice.repository;

import org.fzl.inventoryservice.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> {}

