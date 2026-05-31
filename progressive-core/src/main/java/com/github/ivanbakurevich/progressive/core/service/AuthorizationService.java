package com.github.ivanbakurevich.progressive.core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.stereotype.Component;

@Component("auth")
@Slf4j
public class AuthorizationService {
    //TODO task: exception handlling (now http500 to gateway)
    //TODO logging
    //TODO task: rbac to abac

    public boolean isAdmin(MethodSecurityExpressionOperations root) {
        return root.hasRole("ADMIN");
    }

    public boolean isUser(MethodSecurityExpressionOperations root) {
        return root.hasRole("USER");
    }

    public boolean isAnyRole(MethodSecurityExpressionOperations root) {
        return root.hasAnyRole("USER", "ADMIN");
    }
}
