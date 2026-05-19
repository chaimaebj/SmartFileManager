package com.smartfilemanager.core.rules;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.smartfilemanager.core.models.FileItem;

public class DuplicateDetector {

    public Map<String, List<FileItem>> findDuplicates(List<FileItem> files) {
        Map<String, List<FileItem>> map = new HashMap<>();

        for (FileItem f : files) {
            if (f.isDirectory()) continue;

            String hash = computeHash(f.getPath());
            map.computeIfAbsent(hash, k -> new ArrayList<>()).add(f);
        }

        return map.entrySet().stream()
            .filter(e -> e.getValue().size() > 1)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private String computeHash(Path path) {
        try (InputStream is = Files.newInputStream(path)) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (Exception e) {
            return "";
        }
    }
}
