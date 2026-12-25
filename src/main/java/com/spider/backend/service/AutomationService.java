
package com.spider.backend.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;

@Service
public class AutomationService {

    public String openApplication(String appName) {

        if (appName == null || appName.trim().isEmpty()) {
            return "Please specify an application to open.";
        }

        appName = appName.trim();

        try {

            String script = """
                    $appName = $env:SPIDER_APP_NAME

                    # Search registered Windows applications
                    $app = Get-StartApps |
                        Where-Object { $_.Name -like "*$appName*" } |
                        Select-Object -First 1

                    if ($app) {

                        Start-Process explorer.exe `
                            -ArgumentList "shell:AppsFolder\\$($app.AppID)"

                        Write-Output "SUCCESS"
                        exit
                    }

                    # Search Start Menu shortcuts
                    $folders = @(
                        "$env:APPDATA\\Microsoft\\Windows\\Start Menu\\Programs",
                        "$env:ProgramData\\Microsoft\\Windows\\Start Menu\\Programs"
                    )

                    $shortcut = Get-ChildItem $folders `
                        -Filter "*.lnk" `
                        -Recurse `
                        -ErrorAction SilentlyContinue |
                        Where-Object { $_.BaseName -like "*$appName*" } |
                        Select-Object -First 1

                    if ($shortcut) {

                        Start-Process $shortcut.FullName

                        Write-Output "SUCCESS"
                        exit
                    }

                    Write-Output "NOT_FOUND"
                    """;

            // Encode PowerShell script
            byte[] scriptBytes = script.getBytes(StandardCharsets.UTF_16LE);

            String encodedScript = Base64.getEncoder()
                    .encodeToString(scriptBytes);

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-EncodedCommand",
                    encodedScript
            );

            // Pass application name safely
            processBuilder.environment()
                    .put("SPIDER_APP_NAME", appName);

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // Capture all PowerShell output
            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            process.getInputStream(),
                            StandardCharsets.UTF_8
                    ))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line.trim());
                }
            }

            int exitCode = process.waitFor();

            String result = output.toString();

            System.out.println("PowerShell Output: " + result);
            System.out.println("PowerShell Exit Code: " + exitCode);

            if (result.contains("SUCCESS")) {

                return "🕷️ Opening " + appName + " now.";
            }

            if (result.contains("NOT_FOUND")) {

                return "I couldn't find " + appName
                        + " in your Windows applications.";
            }

            return "Unable to open " + appName
                    + ". PowerShell returned: " + result;

        } catch (Exception e) {

            e.printStackTrace();

            return "Error while opening " + appName
                    + ": " + e.getMessage();
        }
    }
}