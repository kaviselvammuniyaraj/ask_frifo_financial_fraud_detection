package com.ask.ingestion;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.cloud.stream.function.StreamBridge;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionIngestionController {

    private final StreamBridge streamBridge;

    public TransactionIngestionController(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void ingestTransaction(@Valid @RequestBody TransactionDTO transaction) {
        streamBridge.send("raw-transactions-out-0", transaction);
    }
}

