package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaContext;
import io.github.jimmyferiawan.javelin.inertia.InertiaContextHolder;
import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import io.github.jimmyferiawan.javelin.inertia.InertiaRequest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Binds an {@link InertiaContext} to the request thread and clears it afterwards.
 *
 * <p>Also consumes one-shot flash data and validation errors, and turns a redirect on a non-GET
 * request into {@code 303}, as the protocol requires after a mutation. The status has to change
 * inside {@code sendRedirect}, because the response is committed by the time the filter regains
 * control.</p>
 */
public class InertiaContextFilter extends OncePerRequestFilter {

    private final InertiaConfig config;

    InertiaContextFilter(InertiaConfig config) {
        this.config = config;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        InertiaContext context = new InertiaContext(
                InertiaRequest.of(request.getMethod(), url(request), request::getHeader), config);
        InertiaContextHolder.set(context);
        try {
            consumeOneShotData(request, context);
            chain.doFilter(request, isMutation(request) ? new SeeOtherResponse(response) : response);
        } finally {
            InertiaContextHolder.clear();
        }
    }

    private void consumeOneShotData(HttpServletRequest request, InertiaContext context) {
        HttpSession session = request.getSession(false);
        Map<String, Object> flash = session == null ? Map.of() : drain(session, InertiaFlash.FLASH_KEY);
        Map<String, Object> errors = session == null ? Map.of() : drain(session, InertiaFlash.ERRORS_KEY);

        context.share("errors", bagged(errors, request.getHeader(InertiaHeaders.ERROR_BAG)));
        if (!flash.isEmpty()) {
            context.share("flash", flash);
        }
    }

    private static Map<String, Object> bagged(Map<String, Object> errors, String bag) {
        if (bag == null || bag.isBlank()) {
            return errors;
        }
        Map<String, Object> nested = new LinkedHashMap<>();
        nested.put(bag, errors);
        return nested;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> drain(HttpSession session, String key) {
        Object value = session.getAttribute(key);
        if (value instanceof Map<?, ?> map) {
            session.removeAttribute(key);
            return new LinkedHashMap<>((Map<String, Object>) map);
        }
        return Map.of();
    }

    private static boolean isMutation(HttpServletRequest request) {
        String method = request.getMethod();
        return !"GET".equals(method) && !"HEAD".equals(method);
    }

    /**
     * Keeps the context for error dispatches.
     *
     * <p>The container forwards to the error page after this filter has cleared the thread, so
     * without this an error page that renders a page (or reads a shared prop) throws
     * "No Inertia context is bound" and answers 500 instead of the intended status.</p>
     *
     * @return always {@code false}
     */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    private static String url(HttpServletRequest request) {
        // An error dispatch reports /error; report the URL the visitor actually asked for.
        Object original = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String uri = original != null ? original.toString() : request.getRequestURI();
        String query = request.getQueryString();
        return query == null || query.isEmpty() ? uri : uri + "?" + query;
    }

    private static final class SeeOtherResponse extends HttpServletResponseWrapper {

        SeeOtherResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void sendRedirect(String location) {
            setStatus(HttpServletResponse.SC_SEE_OTHER);
            setHeader("Location", location);
        }
    }
}
