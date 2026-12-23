package demo;



import java.security.Principal;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;



@RestController

public class ReportController {

    private final ReportService service;



    public ReportController(ReportService service) {

        this.service = service;

    }



    public record RegionPage(List<ReportService.RegionTotal> items, long total) {}



    @GetMapping("/regions")

    public RegionPage listRegionTotals(Principal principal, @RequestParam("start") long start,

                       @RequestParam("end") long end, @RequestParam("page") int page,

                       @RequestParam("size") int size) {

        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {

            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        }

        var rows = service.totalsByRegion(principal.getName(), new RegionQuery(start, end, page, size));

        return new RegionPage(rows.getContent(), rows.getTotalElements());

    }



    @ExceptionHandler(RegionQuery.InvalidQuery.class)

    @ResponseStatus(HttpStatus.BAD_REQUEST)

    void invalidRequest() {}

}

