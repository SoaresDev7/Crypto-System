package com.projeto.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.projeto.crypto.api.controllers.*;
import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.usecase.services.*;
import com.projeto.crypto.infrastructure.db.repository.UserRepositoryImpl;
import com.projeto.crypto.infrastructure.db.repository.WalletRepositoryImpl;
import com.projeto.crypto.infrastructure.external.*;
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
        NotificationProvider notificationProvider = new LogNotificationProvider();
        walletService = new WalletService(walletRespoitory);
        walletController = new WalletController(walletService);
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

                Integer userId = jwtProvider.getUserIdFromToken(token);

                System.out.println("DEBUG: ID extraído do Token: " + userId);
                ctx.attribute("userId", userId);

            } catch (Exception e) {
                System.err.println("Erro na validação: " + e.getMessage());
                ctx.status(401).result("Sessão inválida");
            }
        });

        // PÁGINAS (Renderização HTML)
        app.get("/", ctx -> ctx.render("dashboard.html"), Role.ANYONE);
        app.get("/dashboard", ctx -> ctx.render("dashboard.html"), Role.ANYONE);
        app.get("/login", ctx -> ctx.render("login.html"), Role.ANYONE);
        app.get("/register", ctx -> ctx.render("register.html"), Role.ANYONE);
        app.get("/wallet", ctx -> ctx.render("wallet.html"));

        // NOVA ROTA: Abre a página de verificação onde o usuário digita o código
        app.get("/verify", ctx -> ctx.render("verify.html"), Role.ANYONE);

        // API (Lógica de Negócio)
        app.post("/login", authController::login, Role.ANYONE);
        app.post("/register", userController::register, Role.ANYONE);


        // ATUALIZADO: Processa o código de ativação enviado pelo formulário do verify.html
        app.post("/api/users/verify", userController::verifyEmail, Role.ANYONE);

        // ROTAS DE MERCADO E CARTEIRA
        app.get("/api/market/top", marketController::getTopCoins, Role.ANYONE);
        app.get("/api/market/{id}/history", marketController::getHistory, Role.ANYONE);
        app.get("/api/wallet/history", walletController::getHistory, Role.USER);
        app.get("/api/wallet/summary", walletController::getSummary, Role.USER); // Importante para o saldo aparecer

        app.post("/api/wallet/deposit", walletController::deposit, Role.USER);
        app.post("/api/wallet/withdraw", walletController::withdraw, Role.USER);

        app.post("/api/trade/buy", tradeController::buy, Role.USER);
        app.post("/api/trade/sell", tradeController::sell, Role.USER);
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