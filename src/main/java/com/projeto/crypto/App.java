package com.projeto.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.projeto.crypto.api.controllers.*;
import com.projeto.crypto.core.domain.enums.Role;
import com.projeto.crypto.core.usecase.interfaces.EmailNotificationProvider;
import com.projeto.crypto.core.usecase.interfaces.LogNotificationProvider;
import com.projeto.crypto.core.usecase.services.*;
import com.projeto.crypto.infrastructure.db.jdbc.NotificationRepository;
import com.projeto.crypto.infrastructure.db.jdbc.UserRepositoryImpl;
import com.projeto.crypto.infrastructure.db.jdbc.WalletRepositoryImpl;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;
import com.projeto.crypto.infrastructure.external.notifications.NotificationManager;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import io.github.cdimascio.dotenv.Dotenv;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.List;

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
    private static TradeService tradeService;
    private static TradeController tradeController;
    private static AdminController adminController;
    private static NotificationController notificationController;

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
        UserRepository userRepository = new UserRepositoryImpl();
        WalletRepositoryImpl walletRepository = new WalletRepositoryImpl();
        NotificationRepository notificationRepository = new NotificationRepository();
        jwtProvider = new JwtProvider();
        emailService = new EmailService();
        authService = new AuthService(userRepository, jwtProvider, emailService);
        authController = new AuthController(authService);
        userService = new UserService(userRepository, emailService, walletRepository);
        userController = new UserController(userService);
        geckoClient = new CoinGeckoClient();
        walletService = new WalletService(walletRepository);
        notificationController = new NotificationController(notificationRepository);

        // AdminController inicializado com as dependências necessárias
        adminController = new AdminController(userService, walletService, geckoClient);

        coinService = new CoinService(geckoClient);
        marketController = new MarketController(coinService, geckoClient);

        walletController = new WalletController(walletService, geckoClient, notificationRepository);

        var logProvider = new LogNotificationProvider();
        var emailProvider = new EmailNotificationProvider(emailService, userService);
        var notificationManager = new NotificationManager(List.of(logProvider, emailProvider));

        tradeService = new TradeService(walletService, geckoClient, notificationManager, userService);
        tradeController = new TradeController(tradeService);
    }

    private static Javalin inicializarJavalin() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        return Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson());
            config.requestLogger.http((ctx, ms) -> {
                logger.info("HTTP {} {} - {}ms", ctx.method(), ctx.path(), ms);
            });
            config.fileRenderer(new JavalinThymeleaf(configurarThymeleaf()));
        }).start(PORTA_PADRAO);
    }

    private static void configurarRotas(Javalin app) {
        // Interceptor de segurança (Middleware)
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
                    return;
                }

                Integer userId = jwtProvider.getUserIdFromToken(token);
                ctx.attribute("userId", userId);

            } catch (Exception e) {
                ctx.status(401).result("Sessão inválida");
            }
        });

        // --- PÁGINAS ---
        app.get("/", ctx -> ctx.render("dashboard.html"), Role.ANYONE);
        app.get("/dashboard", ctx -> ctx.render("dashboard.html"), Role.ANYONE);
        app.get("/login", ctx -> ctx.render("login.html"), Role.ANYONE);
        app.get("/register", ctx -> ctx.render("register.html"), Role.ANYONE);
        app.get("/wallet", ctx -> ctx.render("wallet.html"), Role.USER);
        app.get("/verify", ctx -> ctx.render("verify.html"), Role.ANYONE);

        // Nova Rota: Página de Administração
        app.get("/admin", ctx -> ctx.render("admin.html"), Role.ADMIN);
        app.get("/admin/user-details", ctx -> ctx.render("user-details.html"), Role.ADMIN); // <-- ADICIONE ESTA

        // --- API AUTH ---
        app.post("/login", authController::login, Role.ANYONE);
        app.post("/register", userController::register, Role.ANYONE);
        app.post("/api/users/verify", userController::verifyEmail, Role.ANYONE);
        app.post("/api/auth/forgot-password", authController::forgotPassword, Role.ANYONE);
        app.post("/api/auth/reset-password", authController::resetPassword, Role.ANYONE);

        // --- API MERCADO E CARTEIRA ---
        app.get("/api/market/top", marketController::getTopCoins, Role.ANYONE);
        app.get("/api/market/{id}/history", marketController::getHistory, Role.ANYONE);
        app.get("/api/wallet/history", walletController::getHistory, Role.USER);
        app.get("/api/wallet/summary", walletController::getSummary, Role.USER);

        app.post("/api/wallet/deposit", walletController::deposit, Role.USER);
        app.post("/api/wallet/withdraw", walletController::withdraw, Role.USER);

        app.post("/api/wallet/buy", tradeController::buy, Role.USER);
        app.post("/api/wallet/sell", tradeController::sell, Role.USER);

        // --- NOTIFICAÇÕES ---
        app.get("/api/notifications", notificationController::getMyNotifications, Role.USER);
        app.patch("/api/notifications/{id}/read", notificationController::read, Role.USER);

        // --- ROTAS EXCLUSIVAS ADMIN ---
        app.get("/api/admin/stats/global", adminController::getGlobalSts, Role.ADMIN);
        app.get("/api/admin/users", adminController::listUsers, Role.ADMIN);
        app.get("/api/admin/users/{id}", adminController::getUserDetails, Role.ADMIN);
        app.patch("/api/admin/users/{id}/status", adminController::toggleStatus, Role.ADMIN);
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