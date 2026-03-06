package com.projeto.crypto;

import com.projeto.crypto.api.controllers.AuthController;
import com.projeto.crypto.api.controllers.MarketController;
import com.projeto.crypto.api.controllers.UserController;
import com.projeto.crypto.api.controllers.WalletController;
import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.usecase.services.AuthService;
import com.projeto.crypto.core.usecase.services.CoinService;
import com.projeto.crypto.core.usecase.services.UserService;
import com.projeto.crypto.core.usecase.services.WalletService;
import com.projeto.crypto.infrastructure.db.repository.UserRepositoryImpl;
import com.projeto.crypto.infrastructure.external.CoinGeckoClient;
import com.projeto.crypto.infrastructure.external.EmailService;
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
    private static EmailService emailService;
    private static JwtProvider jwtProvider;
    private static CoinGeckoClient geckoClient;
    private static CoinService coinService;
    private static MarketController marketController;
    private static WalletController walletController;
    private static WalletService walletService;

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
        return Dotenv.load();
    }

    private static void configurarBanco(Dotenv dotenv) {
        Flyway.configure()
                .dataSource(dotenv.get("DB_URL"), dotenv.get("DB_USER"), dotenv.get("DB_PASS"))
                .load().migrate();
    }

    private static void registrarServicos() {
        var userRepository = new UserRepositoryImpl();
        jwtProvider = new JwtProvider();
        emailService = new EmailService();
        authService = new AuthService(userRepository, jwtProvider);
        authController = new AuthController(authService);
        userService = new UserService(userRepository, emailService);
        userController = new UserController(userService);
        geckoClient = new CoinGeckoClient();
        coinService = new CoinService(geckoClient);
        marketController = new MarketController(coinService, geckoClient);
        var walletRespoitory = new WalletRepositoryImpl();
        walletService = new WalletService(walletRespoitory);
        walletController = new WalletController(walletService);

    }

    private static Javalin inicializarJavalin() {
        return Javalin.create(config -> {
            config.requestLogger.http((ctx, ms) -> {
                logger.info("HTTP {} {} - {}ms", ctx.method(), ctx.path(), ms);
            });

            config.fileRenderer(new JavalinThymeleaf(configurarThymeleaf()));
        }).start(PORTA_PADRAO);
    }

    private static void configurarRotas(Javalin app) {
        app.beforeMatched(ctx -> {
            var permittedRoles = ctx.routeRoles();

            if (permittedRoles.isEmpty() || permittedRoles.contains(Role.ANYONE)) {
                return;
            }

            String authHeader = ctx.header("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ctx.status(401).result("Token ausente.");
                return;
            }

            try {
                String token = authHeader.substring(7);
                Role userRole = jwtProvider.getRoleFromToken(token);
                if (!permittedRoles.contains(userRole)) {
                    ctx.status(403).result("Acesso negado.");
                }
            } catch (Exception e) {
                ctx.status(401).result("Sessão inválida.");
            }
        });

        app.get("/", ctx -> ctx.result("CryptoSystem On"), Role.ANYONE);
        app.post("/login", authController::login, Role.ANYONE);
        app.post("/register", userController::register, Role.ANYONE);
        app.get("/verify", userController::verifyEmail, Role.ANYONE);
        app.get("/api/market/top", marketController::getTopCoins, Role.ANYONE);
        app.get("/api/market/{id}/history", marketController::getHistory, Role.ANYONE);
        app.get("/api/wallet/history", walletController::getHistory, Role.USER);
        app.post("/api/wallet/deposit", walletController::deposit, Role.USER);
        app.post("/api/wallet/withdraw", walletController::withdraw, Role.USER);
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
}