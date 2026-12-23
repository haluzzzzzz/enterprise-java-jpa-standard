package demo;



import org.springframework.data.domain.*;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



@Service

public class ReportServiceImpl implements ReportService {

    private final ReportRepository reports;



    public ReportServiceImpl(ReportRepository reports) {

        this.reports = reports;

    }



    @Override

    @Transactional(readOnly = true)

    public Page<RegionTotal> totalsByRegion(String owner, RegionQuery query) {

        if (owner == null || owner.isBlank()) {

            throw new IllegalArgumentException("Missing authenticated owner");

        }

        var page = PageRequest.of(query.page(), query.size());

        return reports.sumByRegion(owner, query.start(), query.end(), page)

                .map(row -> new RegionTotal(row.getRegion(), row.getTotal()));

    }

}

