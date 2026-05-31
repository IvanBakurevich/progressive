package com.github.ivanbakurevich.progressive.core.util;

import com.github.ivanbakurevich.progressive.core.entity.BaseEntity;
import com.github.ivanbakurevich.progressive.core.exception.EntityNotFoundException;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class ValidationUtils {

    public static <E extends BaseEntity> void verifyAllIdsFound(
            Collection<E> foundEntities,
            Collection<Long> requestedIds,
            String entityName) {

        if (foundEntities.size() < requestedIds.size()) {
            Set<Long> foundIds = foundEntities.stream()
                    .map(BaseEntity::getId)
                    .collect(Collectors.toSet());

            List<Long> missingIds = requestedIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();

            throw new EntityNotFoundException(
                    String.format("%s not found for IDs: %s", entityName, missingIds)
            );
        }
    }
}
