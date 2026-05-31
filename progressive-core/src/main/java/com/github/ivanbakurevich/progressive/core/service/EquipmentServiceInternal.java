package com.github.ivanbakurevich.progressive.core.service;

import com.github.ivanbakurevich.progressive.core.entity.Equipment;

import java.util.Collection;
import java.util.List;

public interface EquipmentServiceInternal {

    List<Equipment> requireEquipmentsByIds(Collection<Long> ids);
}
