package com.projeto.crypto;

import com.projeto.crypto.api.controllers.AuthController;
import com.projeto.crypto.api.controllers.UserController;
import com.projeto.crypto.core.usecase.services.AuthService;
import com.projeto.crypto.core.usecase.services.UserService;
import com.projeto.crypto.infrastructure.db.repository.UserRepositoryImpl;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import io.github.cdimascio.dotenv.Dotenv;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);
    private static final int PORTA_PADRAO = 8000;

    private static AuthService authService;
    private static UserService userService;
    private static AuthController authController;
    private static UserController userController;


    public static void main(String[] args) {
        try {
            logger.info("Iniciando setup da Crypto System...");

            Dotenv dotenv = configurarAmbiente();
            configurarBanco(dotenv);
            registrarServicos();

            Javalin app = inicializarJavalin();
            configurarRotas(app);

            logger.info("Servidor online na porta {}", PORTA_PADRAO);
        } catch (Exception e) {
            logger.error("Erro fatal na inicialização: ", e);
            System.exit(1);
        }
    }

    private static Dotenv configurarAmbiente() {
        logger.debug("Carregando variáveis de ambiente...");
        return Dotenv.load();
    }

    private static void configurarBanco(Dotenv dotenv) {
        logger.info("Executando migrações do banco de dados...");
        Flyway flyway = Flyway.configure()
                .dataSource(dotenv.get("DB_URL"), dotenv.get("DB_USER"), dotenv.get("DB_PASS"))
                .load();
        flyway.migrate();
    }

    private static void registrarServicos() {
        logger.info("Registrando serviços e controladores...");
        var userRepository = new UserRepositoryImpl();
        var jwtProvider = new JwtProvider();

        authService = new AuthService(userRepository, jwtProvider);
        authController = new AuthController(authService);

        userService = new UserService(userRepository);
        userController = new UserController(userService);
    }

    private static Javalin inicializarJavalin() {
        return Javalin.create(config -> {
            config.requestLogger.http((ctx, ms) -> {
                logger.info("HTTP {} {} - {}ms", ctx.method(), ctx.path(), ms);
            });

            config.fileRenderer(new JavalinThymeleaf(configurarThymeleaf()));
        }).start(PORTA_PADRAO);
    }

    private static TemplateEngine configurarThymeleaf() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        TemplateEngine engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private static void configurarRotas(Javalin app) {
        logger.info("Configurando rotas da API...");

        app.get("/", ctx -> ctx.result("CryptoSystem On"));

        app.post("/login", authController::login);
        app.post("/register", userController::register);
    }
}