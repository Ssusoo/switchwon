package com.switchwon.core.repository;

import com.switchwon.core.domain.ForexOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForexOrderRepository extends JpaRepository<ForexOrder, Long> {
    List<ForexOrder> findAllByOrderByIdDesc();
}
