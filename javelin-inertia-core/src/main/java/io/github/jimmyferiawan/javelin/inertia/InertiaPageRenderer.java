package io.github.jimmyferiawan.javelin.inertia;

/**
 * Renders the initial HTML document that carries the page payload.
 *
 * <p>Implemented by the optional Thymeleaf module. Core only declares the contract, so an
 * application that serves Inertia JSON without server-side rendering still works.</p>
 */
public interface InertiaPageRenderer {

    /**
     * @param page   page to embed in the document
     * @param config configuration of the current application
     * @return complete HTML document
     */
    String render(InertiaPage page, InertiaConfig config);
}
