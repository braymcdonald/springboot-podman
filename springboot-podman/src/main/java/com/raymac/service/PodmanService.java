package com.raymac.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class PodmanService {

    public List<String> listContainers() throws IOException, InterruptedException {
        return executeCommand("podman", "ps", "-a", "--format", "{{.Names}}");
    }

    public String startContainer(String containerName) throws IOException, InterruptedException {
        List<String> result = executeCommand("podman", "start", containerName);
        return result.isEmpty() ? "Container started successfully" : String.join("\n", result);
    }

    public String stopContainer(String containerName) throws IOException, InterruptedException {
        List<String> result = executeCommand("podman", "stop", containerName);
        return result.isEmpty() ? "Container stopped successfully" : String.join("\n", result);
    }

    public List<String> listImages() throws IOException, InterruptedException {
        return executeCommand("podman", "images", "--format", "{{.Repository}}:{{.Tag}}");
    }

    public String runContainer(String image) {
        try {
            List<String> result = executeCommand("podman", "run", "-d", image);
            return result.isEmpty() ? "Container started successfully" : String.join("\n", result);
        } catch (Exception e) {
            return "Error starting container: " + e.getMessage();
        }
    }

    private List<String> executeCommand(String... command) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        Process process = processBuilder.start();
        
        List<String> output = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    output.add(line.trim());
                }
            }
        }
        
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    output.add("ERROR: " + errorLine);
                }
            }
        }
        
        return output;
    }
}