package com.projeto.crypto.core.domain;

import io.javalin.security.RouteRole;


public enum Role implements RouteRole {
    ADMIN,
    USER,
    ANYONE
}
