package example.service;

import minispring.annotation.Autowired;
import minispring.annotation.Logged;
import minispring.annotation.Service;

@Service
public final class GreetingServiceImpl implements GreetingService {
    @Autowired
    private ClockService clockService;

    @Logged
    @Override
    public String greet(String name) {
        return "Hello, " + name + "! The time is " + clockService.currentTime() + ".";
    }
}

