package example.web;

import java.util.Map;
import example.service.GreetingService;
import minispring.annotation.Autowired;
import minispring.annotation.GetMapping;
import minispring.annotation.RestController;

@RestController
public final class GreetingController {
    @Autowired
    private GreetingService greetingService;

    @GetMapping("/hello")
    public String hello(Map<String, String> query) {
        return greetingService.greet(query.getOrDefault("name", "Spring learner"));
    }
}

