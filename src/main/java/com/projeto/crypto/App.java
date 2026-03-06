package com.projeto.crypto;

import com.projeto.crypto.api.controllers.AuthController;
import com.projeto.crypto.api.controllers.UserController;
import com.projeto.crypto.api.controllers.WalletController;
import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.usecase.services.AuthService;
import com.projeto.crypto.core.usecase.services.UserService;
import com.projeto.crypto.core.usecase.services.WalletService;
import com.projeto.crypto.infrastructure.db.repository.UserRepositoryImpl;
import com.projeto.crypto.infrastructure.db.repository.WalletRepositoryImpl;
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
    private static WalletController walletController;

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

    private static Dotenv configurarAmbiente() { return Dotenv.load(); }

    private static void configurarBanco(Dotenv dotenv) {
        Flyway.configure()
                .dataSource(dotenv.get("DB_URL"), dotenv.get("DB_USER"), dotenv.get("DB_PASS"))
                .load().migrate();
    }

    private static void registrarServicos() {
        var userRepository = new UserRepositoryImpl();
        var walletRepository = new WalletRepositoryImpl(); // novo

        jwtProvider = new JwtProvider();
        emailService = new EmailService();
        authService = new AuthService(userRepository, jwtProvider);
        authController = new AuthController(authService);
        userService = new UserService(userRepository, emailService);
        userController = new UserController(userService);
        var walletService = new WalletService(walletRepository); // novo
        walletController = new WalletController(walletService); // nov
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

            // 1. Se a rota for pública (ANYONE), ignora a verificação de token
            if (permittedRoles.isEmpty() || permittedRoles.contains(Role.ANYONE)) {
                return;
            }

            // 2. Verifica se o cabeçalho Authorization está presente
            String authHeader = ctx.header("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ctx.status(401).result("Token ausente.");
                return;
            }

            try {
                String token = authHeader.substring(7);

                // 3. Validação de Acesso (Role)
                Role userRole = jwtProvider.getRoleFromToken(token);
                if (!permittedRoles.contains(userRole)) {
                    ctx.status(403).result("Acesso negado.");
                    return;
                }

                // --- NOVA ADIÇÃO (ISSUE 6): Injeção do ID do Usuário ---
                // Extraímos o ID do token e guardamos no contexto para uso nos Controllers
                Long userId = jwtProvider.getUserIdFromToken(token);
                ctx.attribute("userId", userId);

            } catch (Exception e) {
                ctx.status(401).result("Sessão inválida.");
            }
        });

        // Rotas de Autenticação e Registro
        app.get("/", ctx -> ctx.result("CryptoSystem On"), Role.ANYONE);
        app.post("/login", authController::login, Role.ANYONE);
        app.post("/register", userController::register, Role.ANYONE);
        app.get("/verify", userController::verifyEmail, Role.ANYONE);

        // Rotas Financeiras (Protegias)
        app.get("/balance", walletController::getBalance, Role.USER);
        app.post("/deposit", walletController::deposit, Role.USER);
        app.post("/withdraw", walletController::withdraw, Role.USER);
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