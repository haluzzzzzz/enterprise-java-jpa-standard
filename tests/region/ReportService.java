package demo;



import org.springframework.data.domain.Page;



public interface ReportService {

    record RegionTotal(String region, long cents) {}

    Page<RegionTotal> totalsByRegion(String owner, RegionQuery query);

}

