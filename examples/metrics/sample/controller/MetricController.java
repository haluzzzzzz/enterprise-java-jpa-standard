package sample.controller;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import sample.dto.Metric;
import sample.service.MetricService;

@RestController
@RequestMapping("/metrics")
public class MetricController {
    private final MetricService service;

    public MetricController(MetricService service) {
        this.service = service;
    }

    // 认证层保证名称是稳定、唯一的用户标识。
    @GetMapping
    public List<Metric> list(Principal principal, @RequestParam("start") Instant start,
                             @RequestParam("end") Instant end) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return service.summarize(principal.getName(), start, end);
    }
}
