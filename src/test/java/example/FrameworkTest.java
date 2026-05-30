package example;

import java.util.Map;
import example.service.GreetingService;
import minispring.context.ApplicationContext;
import minispring.web.MiniDispatcher;

public final class FrameworkTest {
    private FrameworkTest() {
    }

    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext("example");

        GreetingService greetingService = context.getBean(GreetingService.class);
        String greeting = greetingService.greet("Test");
        assert greeting.startsWith("Hello, Test! The time is ") : greeting;

        MiniDispatcher dispatcher = new MiniDispatcher(context);
        String response = (String) dispatcher.handleGet("/hello", Map.of("name", "Ada"));
        assert response.startsWith("Hello, Ada! The time is ") : response;

        try {
            dispatcher.handleGet("/missing", Map.of());
            throw new AssertionError("Missing routes should fail");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("/missing");
        }

        System.out.println("All framework checks passed.");
    }
}

