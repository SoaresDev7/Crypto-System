package com.projeto.crypto.api.controllers;

import com.projeto.crypto.infrastructure.db.repository.NotificationRepository;
import io.javalin.http.Context;

public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    public void getMyNotifications(Context ctx) {
        Integer userId = ctx.attribute("userId");
        ctx.json(repository.findUnreadByUser(userId));
    }

    public void read(Context ctx) {
        Integer id = Integer.parseInt(ctx.pathParam("id"));
        repository.markAsRead(id);
        ctx.status(204);
    }
}
