package com.demo.demo.repository;

import com.demo.demo.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreRepository extends JpaRepository<Store, Long> {
    List<Store> findAllByEventId(Long eventId);
}
