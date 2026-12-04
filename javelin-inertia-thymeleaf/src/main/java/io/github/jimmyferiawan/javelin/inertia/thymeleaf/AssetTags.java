package io.github.jimmyferiawan.javelin.inertia.thymeleaf;

import java.util.List;

/**
 * Asset URLs the root document must load.
 *
 * <p>Only URLs, never markup: the template owns the tags, so nothing user-supplied can reach the
 * document as HTML.</p>
 *
 * @param styles   stylesheet URLs
 * @param modules  ES module URLs, loaded in order
 * @param preloads module preload URLs
 */
public record AssetTags(List<String> styles, List<String> modules, List<String> preloads) {

    public AssetTags {
        styles = List.copyOf(styles);
        modules = List.copyOf(modules);
        preloads = List.copyOf(preloads);
    }

    /**
     * @return tags that load nothing, used before Vite integration is configured
     */
    public static AssetTags empty() {
        return new AssetTags(List.of(), List.of(), List.of());
    }
}
