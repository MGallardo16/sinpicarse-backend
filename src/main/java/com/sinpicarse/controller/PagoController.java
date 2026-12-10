package com.sinpicarse.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/pagos")
public class PagoController {

    private static final String TBK_BASE_URL = "https://webpay3gint.transbank.cl/rswebpaytransaction/api/webpay/v1.2/transactions";
    private static final String COMMERCE_CODE = "597055555532";
    private static final String API_KEY = "579B532A7440BB0C9079DED94D31EA1615BACEB56610332264630D42D0A36B1C";

    private final RestClient restClient = RestClient.builder()
            .baseUrl(TBK_BASE_URL)
            .defaultHeader("Tbk-Api-Key-Id", COMMERCE_CODE)
            .defaultHeader("Tbk-Api-Key-Secret", API_KEY)
            .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
            .build();

    @PostMapping("/crear")
    public ResponseEntity<?> crearTransaccion(@RequestBody Map<String, Object> body) {
        try {
            int amount = ((Number) body.get("amount")).intValue();
            String returnUrl = (String) body.get("returnUrl");
            String buyOrder = "OC-" + System.currentTimeMillis();
            String sessionId = "SES-" + System.currentTimeMillis();

            Map<String, Object> requestBody = Map.of(
                    "buy_order", buyOrder,
                    "session_id", sessionId,
                    "amount", amount,
                    "return_url", returnUrl
            );

            Map response = restClient.post()
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al iniciar Webpay: " + e.getMessage()));
        }
    }

    @PostMapping("/confirmar")
    public ResponseEntity<?> confirmarTransaccion(@RequestBody Map<String, String> body) {
        try {
            String tokenWs = body.get("token_ws");
            Map response = restClient.put()
                    .uri("/{token}", tokenWs)
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al confirmar Webpay: " + e.getMessage()));
        }
    }
}