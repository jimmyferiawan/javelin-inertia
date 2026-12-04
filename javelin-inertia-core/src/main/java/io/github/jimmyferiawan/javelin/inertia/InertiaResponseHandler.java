package io.github.jimmyferiawan.javelin.inertia;

/**
 * Turns a page into the JSON sent to the client, or embedded in the initial HTML document.
 */
public interface InertiaResponseHandler {

    /**
     * @param page page to serialize
     * @return JSON representation
     * @throws IllegalStateException when the page cannot be serialized
     */
    String toJson(InertiaPage page);
}
