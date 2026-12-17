package com.example.orderapp.ordering.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

	@Query("select distinct o from OrderEntity o join o.items i where i.done = false order by o.placedAt, o.id")
	List<OrderEntity> findOpen();
}
