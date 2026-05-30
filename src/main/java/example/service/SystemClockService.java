package example.service;

import java.time.LocalTime;
import minispring.annotation.Service;

@Service
public final class SystemClockService implements ClockService {
    @Override
    public String currentTime() {
        return LocalTime.now().withNano(0).toString();
    }
}

