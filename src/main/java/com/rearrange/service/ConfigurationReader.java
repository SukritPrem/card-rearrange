package com.rearrange.service;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.io.File;

public class ConfigurationReader {

    private int threadCount = 1;
    private int mode = 1;

    public void read(File configFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(configFile);
        document.getDocumentElement().normalize();
        
        Element root = document.getDocumentElement();

        String threadValue = root.getElementsByTagName("Thread").item(0).getTextContent().trim();
        this.threadCount = Integer.parseInt(threadValue);
        if(this.threadCount < 1) {
            this.threadCount = 1; // Ensure thread count is at least 1
            System.out.println("Thread count is less than 1. Setting to 1.");
        }
        if(this.threadCount > 10) {
            this.threadCount = 10; // Ensure thread count does not exceed 10
            System.out.println("Thread count exceeds maximum limit of 10. Setting to 10.");
        }
        String modeValue = root.getElementsByTagName("Mode").item(0).getTextContent().trim();
        this.mode = Integer.parseInt(modeValue);
        if(this.mode < 1 || this.mode > 2) {
            this.mode = 1; // Ensure mode is either 1 or 2
            System.out.println("Invalid mode. Setting to default (1).");
        }
    }

    public int getThreadCount() {
        return threadCount;
    }

    public int getMode() {
        return mode;
    }
}
