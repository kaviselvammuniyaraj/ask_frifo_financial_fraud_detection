package com.ask.engine;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class FraudDetectionEngineIntegrationTest {

    private static final String KAFKA_IMAGE = "confluentinc/cp-kafka:7.6.0";
    private static final String POSTGRES_IMAGE = "postgres:16.4";

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse(POSTGRES_IMAGE))
            .withDatabaseName("frauddb")
            .withUsername("fraud")
            .withPassword("fraudpass");

    @Container
    static final ConfluentKafkaContainer kafka = new ConfluentKafkaContainer(DockerImageName.parse(KAFKA_IMAGE))
            .withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "true");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> 6379);
        registry.add("spring.cloud.stream.kafka.binder.brokers", kafka::getBootstrapServers);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private UserRiskProfileRepository repository;

    @Autowired
    private org.springframework.cloud.stream.function.StreamBridge streamBridge;

    @BeforeAll
    static void createTopics() throws Exception {
        Properties adminProperties = new Properties();
        adminProperties.put("bootstrap.servers", kafka.getBootstrapServers());
        try (AdminClient adminClient = AdminClient.create(adminProperties)) {
            adminClient.createTopics(List.of(
                    new NewTopic("raw-transactions", 1, (short) 1),
                    new NewTopic("fraud-alerts", 1, (short) 1),
                    new NewTopic("approved-transactions", 1, (short) 1))).all().get(30, TimeUnit.SECONDS);
        }
    }

    @Test
    @Timeout(120)
    void shouldPublishFraudAlertWhenHighValueTransactionMatchesBlockedProfile() throws Exception {
        UserRiskProfile profile = new UserRiskProfile("user-001", new java.math.BigDecimal("1000"),
                new java.math.BigDecimal("0"), false);
        repository.saveAndFlush(profile);

        TransactionEvent event = new TransactionEvent(
                UUID.randomUUID().toString(),
                "user-001",
                new java.math.BigDecimal("5000"),
                "4111111111111111",
                "merchant-001",
                java.time.Instant.now());

        streamBridge.send("raw-transactions-out-0", event);

        Properties consumerProperties = new Properties();
        consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG, "fraud-engine-test-consumer-" + UUID.randomUUID());
        consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProperties)) {
            consumer.subscribe(List.of("fraud-alerts"));
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(20));
            assertThat(records.count()).isGreaterThan(0);

            boolean foundFraudAlert = false;
            while (records.iterator().hasNext()) {
                var record = records.iterator().next();
                if (record.value().contains("ALERT") && record.value().contains("fraud-alerts")) {
                    foundFraudAlert = true;
                    break;
                }
            }

            assertThat(foundFraudAlert).isTrue();
        }
    }
}

