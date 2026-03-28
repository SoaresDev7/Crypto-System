package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.core.usecase.interfaces.NotificationProvider;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import com.projeto.crypto.infrastructure.security.ValidationUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TradeService {

    private final WalletService walletService;
    private final CoinGeckoClient coinGeckoClient;
    private final UserService userService;
    private final NotificationProvider notificationProvider;

    // A taxa agora pode ser aplicada se você desejar, mas os métodos do WalletService
    // que criamos focam na troca direta. Se quiser cobrar taxa, o cálculo permanece aqui.
    private static final BigDecimal TRANSACTION_RATE = new BigDecimal("0.02");

    public TradeService(WalletService walletService, CoinGeckoClient coinGeckoClient, NotificationProvider notificationProvider, UserService userService) {
        this.walletService = walletService;
        this.coinGeckoClient = coinGeckoClient;
        this.notificationProvider = notificationProvider;
        this.userService = userService;
    }

    public void buy(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        // 1. Chamamos o novo método do WalletService que centraliza a lógica de compra
        // Ele já verifica saldo USD, busca preço no cache e atualiza ambos os saldos.
        walletService.buyCoin(userId, coinId, amount, coinGeckoClient);

        // 2. Cálculo apenas para a notificação (para mostrar o total gasto no e-mail)
        BigDecimal price = coinGeckoClient.getCoinPrice(coinId, baseCurrency);
        BigDecimal totalCost = price.multiply(amount);

        enviarNotificacao(userId, "COMPRA", coinId, amount, totalCost);
    }

    public void sell(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        ValidationUtils.validateId(userId);
        ValidationUtils.validateCoinId(coinId);
        ValidationUtils.validateAmount(amount);
        walletService.sellCoin(userId, coinId, amount, coinGeckoClient);

        // 2. Cálculo para a notificação
        BigDecimal price = coinGeckoClient.getCoinPrice(coinId, baseCurrency);
        BigDecimal totalReceived = price.multiply(amount);

        enviarNotificacao(userId, "VENDA", coinId, amount, totalReceived);
    }

    private void enviarNotificacao(Integer userId, String tipo, String coinId, BigDecimal amount, BigDecimal total) {
        ValidationUtils.validateId(userId);
        ValidationUtils.validateCoinId(coinId);
        ValidationUtils.validateAmount(amount);
        try {
            User user = userService.findById(userId);
            if (user == null) return;

            // Formatação segura
            String totalFormatado = total.setScale(2, RoundingMode.HALF_UP).toString();
            String quantidadeFormatada = amount.stripTrailingZeros().toPlainString();

            String htmlContent = getTradeEmailTemplate(user.getUsername(), tipo, coinId, quantidadeFormatada, totalFormatado);
            notificationProvider.send(userId, htmlContent);
        } catch (Exception e) {
            System.err.println("Erro ao enviar notificação de trade: " + e.getMessage());
        }
    }

    public String getTradeEmailTemplate(String userName, String type, String coin, String amount, String total) {
        return "<html><body style='font-family: Arial, sans-serif;'>" +
                "  <div style='background-color: #f8f9fa; padding: 40px;'>" +
                "    <div style='max-width: 500px; margin: auto; background: #fff; padding: 20px; border-radius: 8px; border-top: 5px solid #2ecc71; box-shadow: 0 2px 5px rgba(0,0,0,0.1);'>" +
                "      <h2 style='text-align: center; color: #2c3e50;'>Comprovante de Operação</h2>" +
                "      <p style='color: #7f8c8d;'>Olá, <strong>" + userName + "</strong>,</p>" +
                "      <p>Sua ordem de <strong>" + type + "</strong> foi finalizada:</p>" +
                "      <div style='background: #f1f2f6; padding: 15px; border-radius: 5px; margin: 20px 0;'>" +
                "        <p style='margin: 5px 0;'><strong>Ativo:</strong> " + coin.toUpperCase() + "</p>" +
                "        <p style='margin: 5px 0;'><strong>Quantidade:</strong> " + amount + "</p>" +
                "        <p style='margin: 5px 0; font-size: 18px;'><strong>Total:</strong> <span style='color: #27ae60;'>$ " + total + "</span></p>" +
                "      </div>" +
                "      <p style='font-size: 11px; color: #bdc3c7; text-align: center;'>Gerado em: " + java.time.LocalDateTime.now() + "</p>" +
                "    </div>" +
                "  </div>" +
                "</body></html>";
    }
}