package com.rcm.dashboard.specification;

import com.rcm.dashboard.dto.search.RestaurantSearchCriteria;
import com.rcm.dashboard.entity.Restaurant;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class RestaurantSpecifications {

    private RestaurantSpecifications() {
    }

    public static Specification<Restaurant> fromCriteria(RestaurantSearchCriteria criteria) {
        return Specification
                .where(nameContains(criteria.getName()))
                .and(codeContains(criteria.getCode()))
                .and(regionEquals(criteria.getRegionId()))
                .and(cityContains(criteria.getCity()))
                .and(stateEquals(criteria.getState()))
                .and(statusEquals(criteria.getStatus()));
    }

    private static Specification<Restaurant> nameContains(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    private static Specification<Restaurant> codeContains(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("code")), "%" + code.toLowerCase() + "%");
    }

    private static Specification<Restaurant> regionEquals(Long regionId) {
        if (regionId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("region").get("id"), regionId);
    }

    private static Specification<Restaurant> cityContains(String city) {
        if (!StringUtils.hasText(city)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%");
    }

    private static Specification<Restaurant> stateEquals(String state) {
        if (!StringUtils.hasText(state)) {
            return null;
        }
        return (root, query, cb) -> cb.equal(cb.upper(root.get("state")), state.toUpperCase());
    }

    private static Specification<Restaurant> statusEquals(com.rcm.dashboard.entity.enums.RestaurantStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
