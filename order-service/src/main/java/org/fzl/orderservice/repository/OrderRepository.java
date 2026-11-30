package org.fzl.orderservice.repository;
import org.fzl.orderservice.domain.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderRepository extends JpaRepository<OrderEntity, String> {}