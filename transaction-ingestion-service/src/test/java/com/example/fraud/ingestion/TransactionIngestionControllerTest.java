package com.ask.ingestion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionIngestionController.class)
class TransactionIngestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StreamBridge streamBridge;

    @Test
    void shouldAcceptValidTransactionAndReturnAccepted() throws Exception {
        String payload = """
                {
                  "transactionId": "tx-001",
                  "userId": "user-001",
                  "amount": 125.50,
                  "cardNumber": "4111111111111111",
                  "merchantId": "merchant-001",
                  "timestamp": "2026-07-23T10:15:30Z"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isAccepted());

        verify(streamBridge).send(eq("raw-transactions-out-0"), any(TransactionDTO.class));
    }

    @Test
    void shouldRejectInvalidTransaction() throws Exception {
        String payload = """
                {
                  "transactionId": "",
                  "userId": "",
                  "amount": -10,
                  "cardNumber": "123",
                  "merchantId": "",
                  "timestamp": "2100-01-01T00:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isBadRequest());
    }
}

