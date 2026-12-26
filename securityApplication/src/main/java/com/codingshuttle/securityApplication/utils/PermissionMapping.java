package com.codingshuttle.securityApplication.utils;

import com.codingshuttle.securityApplication.enums.Permission;
import com.codingshuttle.securityApplication.enums.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.codingshuttle.securityApplication.enums.Permission.POST_CREATE;
import static com.codingshuttle.securityApplication.enums.Permission.POST_DELETE;
import static com.codingshuttle.securityApplication.enums.Permission.POST_UPDATE;
import static com.codingshuttle.securityApplication.enums.Permission.POST_VIEW;
import static com.codingshuttle.securityApplication.enums.Permission.USER_CREATE;
import static com.codingshuttle.securityApplication.enums.Permission.USER_DELETE;
import static com.codingshuttle.securityApplication.enums.Permission.USER_UPDATE;
import static com.codingshuttle.securityApplication.enums.Permission.USER_VIEW;

public final class PermissionMapping {

    private static final Map<Role, Set<Permission>> rolePermissionMap = Map.of(
            Role.ADMIN, Set.of(POST_VIEW,
                    POST_CREATE,
                    POST_UPDATE,
                    POST_DELETE,
                    USER_VIEW,
                    USER_CREATE,
                    USER_UPDATE,
                    USER_DELETE),
            Role.USER, Set.of(POST_VIEW, USER_VIEW),
            Role.CREATOR, Set.of(POST_VIEW, POST_CREATE, POST_UPDATE, POST_DELETE)
    );

    public static Set<SimpleGrantedAuthority> getAuthorities(Role role) {
        return rolePermissionMap.get(role)
                .stream()
                .map(permission -> new SimpleGrantedAuthority(permission.name()))
                .collect(Collectors.toSet());
    }
}
