package kg.alatoo.gym.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.exception.GymException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;
import java.util.Map;

/**
 * Turns business exceptions into user-friendly messages for the web UI.
 * POST: go back to the previous page and show the message (flash attribute).
 * GET: show the error page.
 */
@ControllerAdvice(assignableTypes = {HomeController.class, CustomerController.class, AdminController.class})
@Order(2)
public class GlobalExceptionHandler {

    @ExceptionHandler({GymException.class, IllegalArgumentException.class, IllegalStateException.class,
            TypeMismatchException.class, BindException.class})
    public ModelAndView handle(Exception ex, HttpServletRequest request) {
        String message = messageOf(ex);
        String path = request.getRequestURI();

        // the logged in member was deleted meanwhile -> log out
        if (ex instanceof EntityNotFoundException && path.startsWith("/customer")
                && !"POST".equals(request.getMethod())) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            RequestContextUtils.getOutputFlashMap(request).put("error", message);
            return new ModelAndView("redirect:/customer/login");
        }

        if ("POST".equals(request.getMethod())) {
            RequestContextUtils.getOutputFlashMap(request).put("error", message);
            return new ModelAndView("redirect:" + backTo(request));
        }

        HttpStatus status = ex instanceof EntityNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        ModelAndView mav = new ModelAndView("error", Map.of("error", message, "status", status.value()));
        mav.setStatus(status);
        return mav;
    }

    private static String messageOf(Exception ex) {
        if (ex instanceof BindException be && be.getFieldError() != null) {
            FieldError fe = be.getFieldError();
            return "Invalid value for \"" + fe.getField() + "\"";
        }
        if (ex instanceof TypeMismatchException tm) return "Invalid value for \"" + tm.getPropertyName() + "\"";
        return ex.getMessage() == null ? "Operation failed" : ex.getMessage();
    }

    /** Path (+ query) of the Referer header, only local paths are accepted; falls back to the home page. */
    private static String backTo(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null) return "/";
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            if (path == null || path.isEmpty() || !path.startsWith("/")) return "/";
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return "/";
        }
    }
}
