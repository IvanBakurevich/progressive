package com.github.ivanbakurevich.progressive.core.repository;

import com.github.ivanbakurevich.progressive.core.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    boolean existsByName(String name);
}
