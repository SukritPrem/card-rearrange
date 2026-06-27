package com.rearrange;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.rearrange.model.InputData;
import com.rearrange.model.OutputData;
import com.rearrange.service.CardRearrangeService;
import com.rearrange.service.ConfigurationReader;

import java.io.File;
import java.io.FilenameFilter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class App {

    private static final String INPUT_DIR = "Input";
    private static final String OUTPUT_DIR = "Output";
    private static final String CONFIG_FILE = "Configuration.xml";

    public static void main(String[] args) {
        System.out.println("Card Rearrange Program Started.");
        System.out.println("Watching for Configuration.xml in Input folder...");

        File inputDir = new File(INPUT_DIR);
        File outputDir = new File(OUTPUT_DIR);

        if (!inputDir.exists()) {
            inputDir.mkdirs();
        }
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        while (true) {
            File configFile = new File(inputDir, CONFIG_FILE);

            if (configFile.exists()) {
                System.out.println("Configuration.xml detected. Starting processing...");

                try {
                    ConfigurationReader configReader = new ConfigurationReader();
                    configReader.read(configFile);

                    int threadCount = configReader.getThreadCount();
                    int mode = configReader.getMode();



                    System.out.println("Thread count: " + threadCount);
                    System.out.println("Mode: " + mode);

                    File[] jsonFiles = inputDir.listFiles(new FilenameFilter() {
                        @Override
                        public boolean accept(File dir, String name) {
                            // system.out.println("Checking file: " + name);
                            // system.out.println(File(dir, name).getAbsolutePath());
                            return name.toLowerCase().endsWith(".json");
                        }
                    });
                    

                    if (jsonFiles == null || jsonFiles.length == 0) {
                        System.out.println("No JSON files found in Input folder.");
                        System.exit(0);
                    } else {
                        System.out.println("Found " + jsonFiles.length + " JSON file(s) to process.");
                        processFiles(jsonFiles, outputDir, threadCount, mode);
                    }

                    configFile.delete();
                    System.out.println("Configuration.xml removed. Waiting for next trigger...");

                } catch (Exception e) {
                    System.err.println("Error during processing: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private static void processFiles(File[] jsonFiles, File outputDir, int threadCount, int mode) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        CardRearrangeService service = new CardRearrangeService();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<OutputResult>> futures = new ArrayList<>();

        for (File jsonFile : jsonFiles) {
            futures.add(executor.submit(() -> {
                System.out.println("[" + Thread.currentThread().getName() + "] Processing: " + jsonFile.getName());

                InputData inputData = mapper.readValue(jsonFile, InputData.class);
                OutputData outputData = service.rearrange(inputData);

                return new OutputResult(jsonFile.getName(), jsonFile, outputData);
            }));
        }

        List<OutputResult> results = new ArrayList<>();
        for (Future<OutputResult> future : futures) {
            results.add(future.get());
        }

        executor.shutdown();

        if (mode == 2) {
            List<OutputData> allOutputs = new ArrayList<>();
            for (OutputResult result : results) {
        
                allOutputs.add(result.outputData);
            }
            OutputData aggregated = service.mergeOutputs(allOutputs);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String outputFileName = "aggregated-result_" + timestamp + ".json";
            File outputFile = new File(outputDir, outputFileName);

            mapper.writeValue(outputFile, aggregated);
            System.out.println("Aggregated output written to: " + outputFile.getName());
        } else {
            for (OutputResult result : results) {
                File outputFile = new File(outputDir, result.fileName);
                mapper.writeValue(outputFile, result.outputData);
                System.out.println("Output written to: " + outputFile.getName());
            }
        }
        
        for (OutputResult result : results) {
            result.inputFile.delete();
            System.out.println("Removed input file: " + result.fileName);
        }
    }

    private static class OutputResult {
        final String fileName;
        final File inputFile;
        final OutputData outputData;

        OutputResult(String fileName, File inputFile, OutputData outputData) {
            this.fileName = fileName;
            this.inputFile = inputFile;
            this.outputData = outputData;
        }
    }
}
