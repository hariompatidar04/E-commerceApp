package com.ecommerce.project.repositories;

import com.ecommerce.project.model.OrderIteam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderIteam,Long>
{
}
