package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaContext;
import io.github.jimmyferiawan.javelin.inertia.InertiaContextHolder;
import io.github.jimmyferiawan.javelin.inertia.InertiaRequest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Binds an {@link InertiaContext} to the request thread and clears it afterwards.
 *
 * <p>Also turns a redirect on a non-GET request into {@code 303}, as the protocol requires after a
 * mutation. The status has to be changed inside {@code sendRedirect}, because the response is
 * already committed by the time the filter regains control.</p>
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
        InertiaContextHolder.set(new InertiaContext(
                InertiaRequest.of(request.getMethod(), url(request), request::getHeader), config));
        try {
            chain.doFilter(request, isMutation(request) ? new SeeOtherResponse(response) : response);
        } finally {
            InertiaContextHolder.clear();
        }
    }

    private static boolean isMutation(HttpServletRequest request) {
        String method = request.getMethod();
        return !"GET".equals(method) && !"HEAD".equals(method);
    }

    private static String url(HttpServletRequest request) {
        String query = request.getQueryString();
        String uri = request.getRequestURI();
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
