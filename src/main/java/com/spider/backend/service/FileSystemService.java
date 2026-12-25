
package com.spider.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

@Service
public class FileSystemService {

    private final String userHome =
            System.getProperty("user.home");

    public String searchFiles(String searchTerm) {

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return "Please specify the file you want to search for.";
        }

        String searchTerm1 = searchTerm.trim().toLowerCase(Locale.ROOT);

        List<Path> searchLocations = new ArrayList<>();

        // Common Windows user folders
        searchLocations.add(Paths.get(userHome, "Desktop"));
        searchLocations.add(Paths.get(userHome, "Documents"));
        searchLocations.add(Paths.get(userHome, "Downloads"));
        searchLocations.add(Paths.get(userHome, "Pictures"));

        List<String> results = new ArrayList<>();

        int maxResults = 10;

        for (Path location : searchLocations) {

            if (!Files.exists(location)) {
                continue;
            }

            try (Stream<Path> paths = Files.walk(location, 8)) {

                paths.filter(Files::isRegularFile)
                     .filter(path -> path.getFileName()
                             .toString()
                             .toLowerCase(Locale.ROOT)
                             .contains(searchTerm))
                     .limit(maxResults - results.size())
                     .forEach(path -> results.add(path.toString()));

            } catch (IOException e) {

                System.out.println(
                        "Unable to search folder: " + location
                );
            }

            if (results.size() >= maxResults) {
                break;
            }
        }

        if (results.isEmpty()) {
            return "Spider couldn't find any files matching: "
                    + searchTerm;
        }

        StringBuilder response = new StringBuilder();

        response.append("🕷️ I found these files:\n\n");

        for (int i = 0; i < results.size(); i++) {

            response.append(i + 1)
                    .append(". ")
                    .append(results.get(i))
                    .append("\n");
        }

        return response.toString();
    }
}
