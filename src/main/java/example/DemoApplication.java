package example;

import java.util.Map;
import minispring.context.ApplicationContext;
import minispring.web.MiniDispatcher;

public final class DemoApplication {
    private DemoApplication() {
    }

    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext("example");
        MiniDispatcher dispatcher = new MiniDispatcher(context);

        Object response = dispatcher.handleGet("/hello", Map.of("name", "Derek"));
        System.out.println("[HTTP] GET /hello?name=Derek");
        System.out.println("[HTTP] response: " + response);
    }
}

