package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.OperationType;
import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.core.usecase.NumberFormatter;
import com.projeto.crypto.infrastructure.external.CoinGeckoClient;

import java.math.BigDecimal;

public class TradeService {

    private final WalletService walletService;
    private final CoinGeckoClient coinGeckoClient;
    private final UserService userService;

    private final NotificationProvider notificationProvider;

    private static final BigDecimal TRANSACTION_RATE = new BigDecimal("0.02");

    public TradeService(WalletService walletService, CoinGeckoClient coinGeckoClient, NotificationProvider notificationProvider, UserService userService) {
        this.walletService = walletService;
        this.coinGeckoClient = coinGeckoClient;
        this.notificationProvider = notificationProvider;
        this.userService = userService;
    }

    public void buy(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        BigDecimal currentPrice = coinGeckoClient.getCoinPrice(coinId, baseCurrency);

        BigDecimal grossCost = currentPrice.multiply(amount);
        BigDecimal rate = grossCost.multiply(TRANSACTION_RATE);
        BigDecimal totalCost = grossCost.add(rate);


        walletService.withdraw(userId, baseCurrency, totalCost, OperationType.BUY_ORDER);
        walletService.deposit(userId, coinId, amount, OperationType.BUY_ASSET);

        User user = userService.findById(userId);

        String totalFormatado = NumberFormatter.formatCurrency(totalCost);
        String quantidadeFormatada = NumberFormatter.formatCrypto(amount);

        String htmlContent = getTradeEmailTemplate(user.getUsername(), "COMPRA", coinId, quantidadeFormatada, totalFormatado);
        notificationProvider.send(userId, htmlContent);
    }

    public void sell(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        BigDecimal currentPrice = coinGeckoClient.getCoinPrice(coinId, baseCurrency);
        BigDecimal grossReceive = currentPrice.multiply(amount);
        BigDecimal rate = grossReceive.multiply(TRANSACTION_RATE);
        BigDecimal netToReceive = grossReceive.subtract(rate);


        walletService.withdraw(userId, coinId, amount, OperationType.SELL_ASSET);
        walletService.deposit(userId, baseCurrency, netToReceive, OperationType.SELL_PROCEEDS);

        User user = userService.findById(userId);

        String totalFormatado = NumberFormatter.formatCurrency(netToReceive);
        String quantidadeFormatada = NumberFormatter.formatCrypto(amount);

        String htmlContent = getTradeEmailTemplate(user.getUsername(), "VENDA", coinId, quantidadeFormatada, totalFormatado);
        notificationProvider.send(userId, htmlContent);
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
                "        <p style='margin: 5px 0; font-size: 18px;'><strong>Total:</strong> <span style='color: #27ae60;'>R$ " + total + "</span></p>" +
                "      </div>" +
                "      <p style='font-size: 11px; color: #bdc3c7; text-align: center;'>Gerado em: " + java.time.LocalDateTime.now() + "</p>" +
                "    </div>" +
                "  </div>" +
                "</body></html>";
    }
}
