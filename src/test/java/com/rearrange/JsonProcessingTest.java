package com.rearrange;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.rearrange.model.InputData;
import com.rearrange.model.OutputData;
import com.rearrange.service.CardRearrangeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JSON file processing integration")
class JsonProcessingTest {

    private ObjectMapper mapper;
    private CardRearrangeService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        service = new CardRearrangeService();
    }

    @Test
    @DisplayName("should deserialize input JSON, transform, and serialize output JSON")
    void testFullPipeline() throws Exception {
        String inputJson = "{\n" +
                "  \"cardTotal\": 3,\n" +
                "  \"cards\": [\n" +
                "    {\"productName\": \"debit-card\", \"cardNumber\": \"1234567890123456\", " +
                "\"accountNumber\": \"1234567890123\", \"balance\": \"55.24\", \"expire-date\": \"01092568\"},\n" +
                "    {\"productName\": \"debit-card\", \"cardNumber\": \"1234567890123457\", " +
                "\"accountNumber\": \"1234567890123\", \"balance\": \"999.89\", \"expire-date\": \"01052569\"},\n" +
                "    {\"productName\": \"prepaid-card\", \"cardNumber\": \"1234567890123458\", " +
                "\"accountNumber\": \"1234567890123\", \"balance\": \"150.00\", \"expire-date\": \"01032569\"}\n" +
                "  ]\n" +
                "}";

        File inputFile = tempDir.resolve("sample.json").toFile();
        mapper.writeValue(inputFile, mapper.readTree(inputJson));

        InputData inputData = mapper.readValue(inputFile, InputData.class);
        OutputData outputData = service.rearrange(inputData);

        File outputFile = tempDir.resolve("output.json").toFile();
        mapper.writeValue(outputFile, outputData);

        OutputData reloaded = mapper.readValue(outputFile, OutputData.class);

        assertEquals(1, reloaded.getAccountTotal());
        assertEquals("1234567890123", reloaded.getAccounts().get(0).getAccountNumber());
        assertEquals("1055.13", reloaded.getAccounts().get(0).getProducts().get(0).getTotalBalance());
    }

    @Test
    @DisplayName("should handle JSON with extra fields gracefully")
    void testExtraFields() throws Exception {
        String inputJson = "{\n" +
                "  \"cardTotal\": 1,\n" +
                "  \"extraField\": \"ignored\",\n" +
                "  \"cards\": [\n" +
                "    {\"productName\": \"debit-card\", \"cardNumber\": \"1111111111111111\", " +
                "\"accountNumber\": \"ACCT001\", \"balance\": \"100.00\", \"expire-date\": \"01012568\", " +
                "\"unknownField\": \"also ignored\"}\n" +
                "  ]\n" +
                "}";

        InputData inputData = mapper.readValue(inputJson, InputData.class);
        OutputData result = service.rearrange(inputData);

        assertEquals(1, result.getAccountTotal());
    }

    @Test
    @DisplayName("should handle empty cards array in JSON")
    void testEmptyCardsJson() throws Exception {
        String inputJson = "{\"cardTotal\": 0, \"cards\": []}";

        InputData inputData = mapper.readValue(inputJson, InputData.class);
        OutputData result = service.rearrange(inputData);

        assertEquals(0, result.getAccountTotal());
        assertTrue(result.getAccounts().isEmpty());
    }

    @Test
    @DisplayName("should serialize output with expire-date hyphenated key")
    void testOutputJsonKeyFormat() throws Exception {
        String inputJson = "{\n" +
                "  \"cardTotal\": 1,\n" +
                "  \"cards\": [{\"productName\": \"debit-card\", \"cardNumber\": \"1111111111111111\", " +
                "\"accountNumber\": \"ACCT001\", \"balance\": \"100.00\", \"expire-date\": \"15062568\"}]\n" +
                "}";

        InputData inputData = mapper.readValue(inputJson, InputData.class);
        OutputData result = service.rearrange(inputData);

        String outputJson = mapper.writeValueAsString(result);

        assertTrue(outputJson.contains("\"expire-date\""));
        assertTrue(outputJson.contains("\"2025-06-15\""));
        assertFalse(outputJson.contains("\"expireDate\""));
    }

    @Test
    @DisplayName("should produce valid JSON that can be re-parsed")
    void testOutputIsValidJson() throws Exception {
        String inputJson = "{\n" +
                "  \"cardTotal\": 2,\n" +
                "  \"cards\": [\n" +
                "    {\"productName\": \"debit-card\", \"cardNumber\": \"1111111111111111\", " +
                "\"accountNumber\": \"ACCT001\", \"balance\": \"100.00\", \"expire-date\": \"01012568\"},\n" +
                "    {\"productName\": \"credit-card\", \"cardNumber\": \"2222222222222222\", " +
                "\"accountNumber\": \"ACCT002\", \"balance\": \"200.00\", \"expire-date\": \"01012569\"}\n" +
                "  ]\n" +
                "}";

        InputData inputData = mapper.readValue(inputJson, InputData.class);
        OutputData result = service.rearrange(inputData);

        String jsonString = mapper.writeValueAsString(result);
        assertDoesNotThrow(() -> mapper.readTree(jsonString));
    }
}
