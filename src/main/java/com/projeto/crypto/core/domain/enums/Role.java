package com.projeto.crypto.core.domain.enums;

import io.javalin.security.RouteRole;


public enum Role implements RouteRole {
    ADMIN,
    USER,
    ANYONE
}
