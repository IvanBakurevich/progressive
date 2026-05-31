package com.github.ivanbakurevich.progressive.core.repository.specification;

import com.github.ivanbakurevich.progressive.core.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.core.entity.Workout;
import com.github.ivanbakurevich.progressive.core.entity.WorkoutItem;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutType;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

@UtilityClass
public class WorkoutSpecifications {

    public Specification<Workout> fromFilter(WorkoutFilter filter) {
        return Stream.of(
                        WorkoutSpecifications.nameLike(filter.name()),
                        WorkoutSpecifications.hasAnyTypeIn(filter.types()),
                        WorkoutSpecifications.hasAnyDifficultyIn(filter.difficulties()),
                        WorkoutSpecifications.hasAnyStatusIn(filter.statuses()),
                        WorkoutSpecifications.itemsCountInRange(filter.minItemsCount(), filter.maxItemsCount()),
                        WorkoutSpecifications.hasOnlyAllowedEquipment(filter.equipmentIds()),
                        WorkoutSpecifications.hasAllMuscleGroups(filter.muscleGroups())
                )
                .filter(Objects::nonNull)
                .reduce(Specification.unrestricted(), Specification::and);
    }

    public Specification<Workout> nameLike(String name) {
        return (root, query, criteriaBuilder) ->
                (name == null || name.isBlank()) ? null :
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public Specification<Workout> hasAnyTypeIn(Set<WorkoutType> types) {
        return hasAnyIn("type", types);

    }

    public Specification<Workout> hasAnyDifficultyIn(Set<DifficultyLevel> difficultyLevels) {
        return hasAnyIn("difficulty", difficultyLevels);

    }

    public Specification<Workout> hasAnyStatusIn(Set<WorkoutStatus> statuses) {
        return hasAnyIn("status", statuses);

    }

    public Specification<Workout> hasAllMuscleGroups(Set<MuscleGroup> groups) {
        return (root, query, cb) -> {
            if (groups == null || groups.isEmpty()) return null;

            Join<Workout, MuscleGroup> join = root.join("muscleGroups");
            query.groupBy(root.get("id"));
            query.having(cb.equal(cb.count(join), (long) groups.size()));
            return join.in(groups);
        };
    }

    public Specification<Workout> itemsCountInRange(Integer min, Integer max) {
        return (root, query, cb) -> {
            if (min == null && max == null) return null;

            // Создаем подзапрос, который считает количество items для каждого workout
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<WorkoutItem> itemRoot = subquery.from(WorkoutItem.class);
            subquery.select(cb.count(itemRoot))
                    .where(cb.equal(itemRoot.get("workout"), root));

            Predicate predicate = cb.conjunction();
            if (min != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(subquery, min.longValue()));
            }
            if (max != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(subquery, max.longValue()));
            }
            return predicate;
        };
    }

    public Specification<Workout> hasOnlyAllowedEquipment(Set<Long> allowedIds) {
        return (root, query, cb) -> {
            if (allowedIds == null || allowedIds.isEmpty()) return null;

            // Подзапрос: найти ID оборудования тренировки, которого НЕТ в списке разрешенных
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Workout> subRoot = subquery.from(Workout.class);
            Join<Object, Object> equipmentJoin = subRoot.join("equipment");

            subquery.select(subRoot.get("id"))
                    .where(cb.and(
                            cb.equal(subRoot.get("id"), root.get("id")),
                            cb.not(equipmentJoin.get("id").in(allowedIds))
                    ));

            // Возвращаем те тренировки, где такой "запрещенный" инвентарь НЕ существует
            return cb.not(cb.exists(subquery));
        };
    }

    private <T extends Enum<T>> Specification<Workout> hasAnyIn(String field, Set<T> values) {
        return (root, query, cb) ->
                (values == null || values.isEmpty()) ? null :
                        root.get(field).in(values);
    }
}
