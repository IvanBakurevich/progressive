package com.github.ivanbakurevich.progressive.core.mapper;

import com.github.ivanbakurevich.progressive.core.entity.BaseEntity;
import org.mapstruct.*;

@MapperConfig(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface BaseMapper<E extends BaseEntity, D> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "auditInfo", ignore = true)
    E toEntity(D dto);

    D toDto(E entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "auditInfo", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    E partialUpdate(D dto, @MappingTarget E entity);

}
