package com.rcm.dashboard.specification;

import com.rcm.dashboard.dto.search.EmployeeSearchCriteria;
import com.rcm.dashboard.entity.Employee;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> fromCriteria(EmployeeSearchCriteria criteria) {
        return Specification
                .where(nameContains(criteria.getName()))
                .and(restaurantEquals(criteria.getRestaurantId()))
                .and(jobRoleEquals(criteria.getJobRole()))
                .and(activeEquals(criteria.getActive()));
    }

    private static Specification<Employee> nameContains(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String like = "%" + name.toLowerCase() + "%";
        return (root, query, cb) -> {
            Predicate first = cb.like(cb.lower(root.get("firstName")), like);
            Predicate last = cb.like(cb.lower(root.get("lastName")), like);
            return cb.or(first, last);
        };
    }

    private static Specification<Employee> restaurantEquals(Long restaurantId) {
        if (restaurantId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("restaurant").get("id"), restaurantId);
    }

    private static Specification<Employee> jobRoleEquals(com.rcm.dashboard.entity.enums.EmployeeRole role) {
        if (role == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("jobRole"), role);
    }

    private static Specification<Employee> activeEquals(Boolean active) {
        if (active == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }
}
