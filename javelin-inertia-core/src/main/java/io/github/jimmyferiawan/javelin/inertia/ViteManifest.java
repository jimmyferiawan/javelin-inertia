package io.github.jimmyferiawan.javelin.inertia;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Reads Vite's {@code .vite/manifest.json}.
 *
 * <p>Plain Java on purpose: both the version and the asset tags are derived from it, and the
 * version is part of the Inertia protocol rather than of the template layer.</p>
 */
public final class ViteManifest {

    private static final String CLASSPATH = "classpath:";

    private final Map<String, Entry> entries;
    private final String version;

    private ViteManifest(Map<String, Entry> entries, String version) {
        this.entries = Map.copyOf(entries);
        this.version = version;
    }

    /**
     * One manifest record.
     *
     * @param file    emitted file
     * @param css     emitted stylesheets
     * @param imports manifest keys of the chunks this record imports
     */
    public record Entry(String file, List<String> css, List<String> imports) {

        public Entry {
            css = List.copyOf(css);
            imports = List.copyOf(imports);
        }
    }

    /**
     * Loads a manifest from a classpath location ({@code classpath:...}) or a file path.
     *
     * @param location    location of the manifest
     * @param classLoader class loader used for classpath locations
     * @return the parsed manifest
     * @throws IllegalStateException when the manifest is missing or malformed
     */
    public static ViteManifest load(String location, ClassLoader classLoader) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(classLoader, "classLoader");
        byte[] bytes;
        try (InputStream in = open(location, classLoader)) {
            bytes = in.readAllBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read Vite manifest at " + location, ex);
        }
        return parse(bytes);
    }

    /**
     * @param bytes raw manifest content
     * @return the parsed manifest
     */
    public static ViteManifest parse(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        try {
            JsonNode root = new ObjectMapper().readTree(new String(bytes, StandardCharsets.UTF_8));
            if (!root.isObject()) {
                throw new IllegalStateException("Vite manifest is not a JSON object");
            }
            Map<String, Entry> entries = new LinkedHashMap<>();
            root.properties().forEach(field -> entries.put(field.getKey(), entry(field.getValue())));
            return new ViteManifest(entries, hash(bytes));
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot parse Vite manifest", ex);
        }
    }

    private static Entry entry(JsonNode node) {
        List<String> css = strings(node.path("css"));
        List<String> imports = strings(node.path("imports"));
        return new Entry(node.path("file").asText(null), css, imports);
    }

    private static List<String> strings(JsonNode node) {
        if (!node.isArray()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        node.forEach(item -> values.add(item.asText()));
        return values;
    }

    private static InputStream open(String location, ClassLoader classLoader) throws IOException {
        if (location.startsWith(CLASSPATH)) {
            String path = location.substring(CLASSPATH.length());
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            InputStream in = classLoader.getResourceAsStream(path);
            if (in == null) {
                throw new IllegalStateException("Vite manifest not found at " + location
                        + ". Build the frontend, or set javelin.inertia.vite.dev-server-url "
                        + "for development.");
            }
            return in;
        }
        return java.nio.file.Files.newInputStream(java.nio.file.Path.of(location));
    }

    private static String hash(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    /**
     * @return asset version derived from the manifest content
     */
    public String version() {
        return version;
    }

    /**
     * @param key manifest key, usually the entry point path
     * @return the record for that key
     * @throws IllegalStateException when the key is absent
     */
    public Entry entry(String key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            throw new IllegalStateException("Vite manifest has no entry '" + key + "'. Known keys: "
                    + entries.keySet() + ". Check javelin.inertia.vite.entry.");
        }
        return entry;
    }

    /**
     * @param key manifest key of the entry point
     * @return manifest keys of the entry and every chunk it imports, transitively
     */
    public List<String> closure(String key) {
        List<String> keys = new ArrayList<>();
        collect(key, keys);
        return keys;
    }

    private void collect(String key, List<String> keys) {
        if (keys.contains(key)) {
            return;
        }
        keys.add(key);
        entry(key).imports().forEach(imported -> collect(imported, keys));
    }
}
