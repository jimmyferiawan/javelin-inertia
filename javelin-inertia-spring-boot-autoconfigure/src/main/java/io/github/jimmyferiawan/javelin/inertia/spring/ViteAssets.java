package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.ViteManifest;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Turns Vite configuration into asset URLs and an asset version.
 *
 * @param tags    asset URLs for the root document
 * @param version asset version sent to the client
 */
public record ViteAssets(AssetTags tags, String version) {

    public ViteAssets {
        Objects.requireNonNull(tags, "tags");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Development mode: the Vite server serves the client and the entry point directly.
     *
     * @param devServerUrl Vite server origin, without a trailing slash
     * @param entry        entry point path as known by Vite
     * @return asset URLs pointing at the dev server
     */
    public static ViteAssets development(String devServerUrl, String entry) {
        String base = devServerUrl.endsWith("/")
                ? devServerUrl.substring(0, devServerUrl.length() - 1)
                : devServerUrl;
        return new ViteAssets(
                new AssetTags(
                        List.of(),
                        List.of(base + "/@vite/client", base + "/" + stripSlash(entry)),
                        List.of()),
                "dev");
    }

    /**
     * Production mode: everything is resolved from the manifest.
     *
     * @param manifest parsed manifest
     * @param entry    manifest key of the entry point
     * @param base     public base path, for example {@code /}
     * @return asset URLs derived from the manifest
     */
    public static ViteAssets production(ViteManifest manifest, String entry, String base) {
        String prefix = base.endsWith("/") ? base : base + "/";
        List<String> keys = manifest.closure(entry);

        Set<String> styles = new LinkedHashSet<>();
        List<String> preloads = new ArrayList<>();
        for (String key : keys) {
            ViteManifest.Entry record = manifest.entry(key);
            record.css().forEach(css -> styles.add(prefix + css));
            if (!key.equals(entry)) {
                preloads.add(prefix + record.file());
            }
        }

        return new ViteAssets(
                new AssetTags(
                        new ArrayList<>(styles),
                        List.of(prefix + manifest.entry(entry).file()),
                        preloads),
                manifest.version());
    }

    private static String stripSlash(String path) {
        return path.startsWith("/") ? path.substring(1) : path;
    }
}
