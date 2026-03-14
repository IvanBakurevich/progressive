package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.entity.BaseEntity;
import org.mapstruct.*;

@MapperConfig
public interface BaseMapper<E extends BaseEntity, D> {

    @Mapping(target = "id", ignore = true)
    E toEntity(D dto);

    D toDto(E entity);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    E partialUpdate(D dto, @MappingTarget E entity);

}
