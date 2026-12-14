package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.Inertia;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponse;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Error page for the tests. It reads a shared prop, which throws unless the filter bound a
 * context for the error dispatch.
 */
@RestController
public class TestErrorController implements ErrorController {

    @RequestMapping("/error")
    public InertiaResponse error(HttpServletRequest request) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int code = status instanceof Integer value ? value : 500;
        Inertia.share("app", "shared");
        return Inertia.render("Errors/Status")
                .with("status", code)
                .with("title", "Error " + code)
                .status(code);
    }
}
