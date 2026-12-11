package com.ywshuttle.transport.security;

import com.ywshuttle.transport.domain.Driver;
import com.ywshuttle.transport.domain.DriverRouteAssignment;
import com.ywshuttle.transport.domain.Route;
import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.domain.Vehicle;
import com.ywshuttle.transport.repository.DriverRouteAssignmentRepository;
import com.ywshuttle.transport.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Decides what a DRIVER may see and change. Admins are never restricted.
 * A driver is tied to a Driver record through UserAccount.driver; a driver account with no
 * linked Driver owns nothing, so it sees nothing (safe default).
 */
@Component
public class AccessPolicy {
    private static final String DRIVER_ID_KEY = "accessPolicy.driverId";
    private static final String ROUTE_IDS_KEY = "accessPolicy.routeIds";
    private static final int NO_DRIVER = -1;

    private final UserAccountRepository users;
    private final DriverRouteAssignmentRepository assignments;

    public AccessPolicy(UserAccountRepository users, DriverRouteAssignmentRepository assignments) {
        this.users = users;
        this.assignments = assignments;
    }

    /** True when the current caller is a DRIVER and therefore limited to their own records. */
    public boolean restricted() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> "ROLE_DRIVER".equals(a.getAuthority()));
    }

    public boolean ownsDriver(Driver driver) {
        Integer me = currentDriverId();
        return me != null && driver != null && me.equals(driver.getDriverId());
    }

    public boolean ownsVehicle(Vehicle vehicle) {
        return vehicle != null && ownsDriver(vehicle.getDriver());
    }

    public boolean onMyRoute(Route route) {
        return route != null && currentRouteIds().contains(route.getRouteId());
    }

    private Integer currentDriverId() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            Object cached = attrs.getAttribute(DRIVER_ID_KEY, RequestAttributes.SCOPE_REQUEST);
            if (cached instanceof Integer id) {
                return id == NO_DRIVER ? null : id;
            }
        }
        Integer id = lookupDriverId();
        if (attrs != null) {
            attrs.setAttribute(DRIVER_ID_KEY, id == null ? NO_DRIVER : id, RequestAttributes.SCOPE_REQUEST);
        }
        return id;
    }

    private Integer lookupDriverId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        UserAccount user = users.findByUsername(auth.getName()).orElse(null);
        if (user == null || user.getDriver() == null) {
            return null;
        }
        return user.getDriver().getDriverId();
    }

    @SuppressWarnings("unchecked")
    private Set<Integer> currentRouteIds() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            Object cached = attrs.getAttribute(ROUTE_IDS_KEY, RequestAttributes.SCOPE_REQUEST);
            if (cached instanceof Set<?> set) {
                return (Set<Integer>) set;
            }
        }
        Set<Integer> routeIds = new HashSet<>();
        Integer me = currentDriverId();
        if (me != null) {
            LocalDate today = LocalDate.now();
            for (DriverRouteAssignment a : assignments.findAll()) {
                boolean mine = a.getDriver() != null && me.equals(a.getDriver().getDriverId());
                boolean active = a.getStartDate() != null && !a.getStartDate().isAfter(today)
                        && (a.getEndDate() == null || !a.getEndDate().isBefore(today));
                if (mine && active && a.getRoute() != null) {
                    routeIds.add(a.getRoute().getRouteId());
                }
            }
        }
        if (attrs != null) {
            attrs.setAttribute(ROUTE_IDS_KEY, routeIds, RequestAttributes.SCOPE_REQUEST);
        }
        return routeIds;
    }
}
