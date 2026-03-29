package com.github.ivanbakurevich.progressive.service;

import com.github.ivanbakurevich.progressive.entity.Equipment;

import java.util.Collection;
import java.util.List;

public interface EquipmentServiceInternal {

    List<Equipment> requireEquipmentsByIds(Collection<Long> ids);
}
