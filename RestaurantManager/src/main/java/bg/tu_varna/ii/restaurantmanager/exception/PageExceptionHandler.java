package bg.tu_varna.ii.restaurantmanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.stream.Collectors;

// Errors from the web pages only. The REST API still uses GlobalExceptionHandler.

@ControllerAdvice(basePackages = "bg.tu_varna.ii.restaurantmanager.controller.page")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PageExceptionHandler {

    @ExceptionHandler({
            BusinessRuleException.class,
            ResourceNotFoundException.class,
            DuplicateResourceException.class,
            IllegalAccessException.class
    })
    public String handle(Exception exception, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        return back(exception.getMessage(), request, redirectAttributes);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public String handleStatus(ResponseStatusException exception, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        return back(exception.getReason(), request, redirectAttributes);
    }

    // invalid form data
    @ExceptionHandler(BindException.class)
    public String handleValidation(BindException exception, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.isBindingFailure()
                        ? "Invalid value for " + error.getField() + "."
                        : error.getDefaultMessage())
                .collect(Collectors.joining(" "));
        return back(message, request, redirectAttributes);
    }

    // returns the user to the page they came from and passes the message to it
    private String back(String message, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("popupError", message);

        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer == null) {
            return "redirect:/";
        }

        URI uri = URI.create(referer);
        String target = uri.getRawPath().substring(request.getContextPath().length()) + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
        String current = request.getRequestURI().substring(request.getContextPath().length()) + (request.getQueryString() == null ? "" : "?" + request.getQueryString());

        // do not reload a page that has just failed, otherwise the redirect never ends
        if (request.getMethod().equals("GET") && target.equals(current)) {
            return "redirect:/";
        }
        return "redirect:" + target;
    }
}