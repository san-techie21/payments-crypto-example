package bank.payments;

import bank.payments.files.PartnerFileChecksum;
import bank.payments.partner.PartnerChannel;
import bank.payments.partner.QuantumSafeChannel;
import bank.payments.signing.PaymentInstructionSigner;
import bank.payments.signing.SettlementSigner;
import bank.payments.vault.CardVault;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.security.GeneralSecurityException;
import java.util.Base64;

/** The payments service: signs payment instructions and settlements, protects card data and talks to partners. */
public final class PaymentsApplication {

    private static final int MAX_BODY_BYTES = 64 * 1024;

    private final PaymentInstructionSigner instructions = new PaymentInstructionSigner();
    private final SettlementSigner settlements = new SettlementSigner();
    private final CardVault vault = new CardVault();
    private final PartnerChannel partners = new PartnerChannel();
    private final QuantumSafeChannel quantumSafe = new QuantumSafeChannel();

    public PaymentsApplication() throws GeneralSecurityException {
    }

    public static void main(String[] args) throws Exception {
        PaymentsApplication app = new PaymentsApplication();
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 8080), 0);
        server.createContext("/payments/sign", app::signPayment);
        server.createContext("/settlements/sign", app::signSettlement);
        server.createContext("/cards/protect", app::protectCard);
        server.createContext("/partners/key", app::partnerKey);
        server.createContext("/files/checksum", app::checksum);
        server.start();
    }

    private void signPayment(HttpExchange exchange) throws IOException {
        answer(exchange, body -> instructions.sign(body));
    }

    private void signSettlement(HttpExchange exchange) throws IOException {
        answer(exchange, body -> settlements.sign(body));
    }

    private void protectCard(HttpExchange exchange) throws IOException {
        answer(exchange, body -> vault.protect(body));
    }

    private void partnerKey(HttpExchange exchange) throws IOException {
        answer(exchange, body -> exchange.getRequestURI().getPath().endsWith("/quantum-safe")
                ? quantumSafe.publicKey() : partners.publicKey());
    }

    private void checksum(HttpExchange exchange) throws IOException {
        answer(exchange, body -> PartnerFileChecksum.of(body));
    }

    private interface Operation {
        byte[] apply(byte[] body) throws GeneralSecurityException;
    }

    private static void answer(HttpExchange exchange, Operation operation) throws IOException {
        try (exchange) {
            byte[] body = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES);
            byte[] result = Base64.getEncoder().encode(operation.apply(body));
            exchange.sendResponseHeaders(200, result.length);
            exchange.getResponseBody().write(result);
        } catch (GeneralSecurityException refused) {
            exchange.sendResponseHeaders(500, -1);
        }
    }
}
