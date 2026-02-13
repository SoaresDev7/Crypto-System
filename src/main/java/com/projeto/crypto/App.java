package com.projeto.crypto;

import io.javalin.Javalin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class App {
    private static final Logger logger = LogManager.getLogger(App.class);

    private static final int PORTA_PADRAO = 8000;


    public static void main(String[] args) {

        var app = Javalin.create(config -> {
            config.requestLogger.http((ctx, ms) -> {
                System.out.println("LOG: " + ctx.method() + " " + ctx.path() + "em " + ms + "ms");
            });
        }).start(PORTA_PADRAO);

        app.get("/", ctx -> ctx.result("CryptoSystem Online"));

        System.out.println("Servidor iniciado com sucesso na porta " + PORTA_PADRAO);
    }
}
