package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaContext;
import io.github.jimmyferiawan.javelin.inertia.InertiaContextHolder;
import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import io.github.jimmyferiawan.javelin.inertia.InertiaLocation;
import io.github.jimmyferiawan.javelin.inertia.InertiaPage;
import io.github.jimmyferiawan.javelin.inertia.InertiaPageRenderer;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponse;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponseHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodReturnValueHandler;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Writes {@link InertiaResponse} and {@link InertiaLocation} results.
 *
 * <p>Claims only those two types, so unrelated controllers keep normal Spring MVC behaviour.</p>
 */
public class InertiaReturnValueHandler implements HandlerMethodReturnValueHandler {

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private static final String HTML = "text/html;charset=UTF-8";

    private final InertiaResponseHandler jsonHandler;
    private final ObjectProvider<InertiaPageRenderer> renderer;

    InertiaReturnValueHandler(InertiaResponseHandler jsonHandler,
                              ObjectProvider<InertiaPageRenderer> renderer) {
        this.jsonHandler = jsonHandler;
        this.renderer = renderer;
    }

    @Override
    public boolean supportsReturnType(MethodParameter returnType) {
        Class<?> type = returnType.getParameterType();
        return InertiaResponse.class.isAssignableFrom(type)
                || InertiaLocation.class.isAssignableFrom(type);
    }

    @Override
    public void handleReturnValue(Object returnValue,
                                  MethodParameter returnType,
                                  ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest) throws IOException {
        mavContainer.setRequestHandled(true);

        HttpServletResponse response = webRequest.getNativeResponse(HttpServletResponse.class);
        InertiaContext context = InertiaContextHolder.current();

        response.setHeader(InertiaHeaders.VARY, InertiaHeaders.INERTIA);

        if (returnValue instanceof InertiaLocation location) {
            writeLocation(location.url(), context, response);
            return;
        }
        writePage((InertiaResponse) returnValue, context, response);
    }

    private void writeLocation(String url, InertiaContext context, HttpServletResponse response) {
        if (context.request().isInertia()) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.setHeader(InertiaHeaders.LOCATION, url);
            return;
        }
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", url);
    }

    private void writePage(InertiaResponse result,
                           InertiaContext context,
                           HttpServletResponse response) throws IOException {
        if (context.request().isInertia() && isVersionMismatch(context)) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.setHeader(InertiaHeaders.LOCATION, context.request().url());
            return;
        }

        InertiaPage page = result.toPage(context);
        result.headers().forEach(response::setHeader);

        if (context.request().isInertia()) {
            response.setStatus(result.status());
            response.setContentType(JSON);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setHeader(InertiaHeaders.INERTIA, "true");
            response.getWriter().write(jsonHandler.toJson(page));
            return;
        }

        InertiaPageRenderer pageRenderer = renderer.getIfAvailable();
        if (pageRenderer == null) {
            throw new IllegalStateException(
                    "An initial (non-Inertia) request needs an HTML renderer, but no "
                            + InertiaPageRenderer.class.getName()
                            + " bean is present. Add javelin-inertia-thymeleaf to the classpath.");
        }
        response.setStatus(result.status());
        response.setContentType(HTML);
        response.getWriter().write(pageRenderer.render(page, context.config()));
    }

    private static boolean isVersionMismatch(InertiaContext context) {
        String clientVersion = context.request().version();
        return clientVersion != null && !clientVersion.equals(context.version());
    }
}
