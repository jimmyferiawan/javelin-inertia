package io.github.jimmyferiawan.javelin.inertia.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration for Javelin Inertia, bound from {@code javelin.inertia.*}.
 */
@ConfigurationProperties(prefix = "javelin.inertia")
public class InertiaProperties {

    /**
     * Registers the return value handler and page renderer.
     */
    private boolean enabled = true;

    /**
     * Thymeleaf template name of the root document, resolved under {@code templates/}.
     */
    private String rootTemplate = "inertia";

    /**
     * Title used when the page has no {@code title} prop.
     */
    private String defaultTitle = "Javelin Inertia";

    /**
     * Explicit asset version. When unset, the Vite manifest hash is used.
     */
    private String version;

    private final Vite vite = new Vite();

    private final Flash flash = new Flash();

    private final Errors errors = new Errors();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRootTemplate() {
        return rootTemplate;
    }

    public void setRootTemplate(String rootTemplate) {
        this.rootTemplate = rootTemplate;
    }

    public String getDefaultTitle() {
        return defaultTitle;
    }

    public void setDefaultTitle(String defaultTitle) {
        this.defaultTitle = defaultTitle;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Vite getVite() {
        return vite;
    }

    public Flash getFlash() {
        return flash;
    }

    public Errors getErrors() {
        return errors;
    }

    /**
     * Vite asset resolution settings.
     */
    public static class Vite {

        /**
         * Enables Vite asset resolution. When disabled, no asset tags are rendered and the asset
         * version stays {@code dev} unless set explicitly.
         */
        private boolean enabled;

        /**
         * When set, development mode is active and the manifest is ignored.
         */
        private String devServerUrl;

        /**
         * Manifest location used in production.
         */
        private String manifestPath = "classpath:static/.vite/manifest.json";

        /**
         * Manifest key of the frontend entry point.
         */
        private String entry = "src/main.ts";

        /**
         * Public base path prepended to emitted asset files.
         */
        private String base = "/";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getDevServerUrl() {
            return devServerUrl;
        }

        public void setDevServerUrl(String devServerUrl) {
            this.devServerUrl = devServerUrl;
        }

        public String getManifestPath() {
            return manifestPath;
        }

        public void setManifestPath(String manifestPath) {
            this.manifestPath = manifestPath;
        }

        public String getEntry() {
            return entry;
        }

        public void setEntry(String entry) {
            this.entry = entry;
        }

        public String getBase() {
            return base;
        }

        public void setBase(String base) {
            this.base = base;
        }
    }

    /**
     * One-shot flash data settings.
     */
    public static class Flash {

        /**
         * Session attribute holding flash data.
         */
        private String sessionKey = "javelin.flash";

        public String getSessionKey() {
            return sessionKey;
        }

        public void setSessionKey(String sessionKey) {
            this.sessionKey = sessionKey;
        }
    }

    /**
     * One-shot validation error settings.
     */
    public static class Errors {

        /**
         * Session attribute holding validation errors.
         */
        private String sessionKey = "javelin.errors";

        public String getSessionKey() {
            return sessionKey;
        }

        public void setSessionKey(String sessionKey) {
            this.sessionKey = sessionKey;
        }
    }
}
