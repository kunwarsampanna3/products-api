

/**
 * Week 1 starter controller.
 * Already provided:
 *   GET /hello   -> a simple greeting
 *   GET /status  -> a simple status message
 * TODO (Lab Activity 3):
 *   Add a new endpoint GET /goodbye that returns the String
 *   "Goodbye from Spring Boot!"
 */

package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class HelloController {

    @Operation(summary = "Get a greeting message",
            description = "Returns a fixed greeting as plain text.")
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Spring Boot!";
    }

    @Operation(summary = "Get the API status",
            description = "Returns a running message with the date on the server.")
    @GetMapping("/status")
    public String status() {
        return "API running - " + LocalDate.now().toString();
    }

    @Operation(summary = "Get a goodbye message",
            description = "Returns a fixed goodbye as plain text.")
    @GetMapping("/goodbye")
    public String goodbye() {
        return "Goodbye from Spring Boot!";
    }

}

