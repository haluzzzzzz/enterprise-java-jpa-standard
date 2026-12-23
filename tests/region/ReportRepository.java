package demo;



import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.Repository;

import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;



public interface ReportRepository extends Repository<Purchase, Long> {

    String VISIBLE_PURCHASES = """

        from Purchase p

        where p.ownerKey = :owner

          and p.deleted = false

          and p.paidAt >= :start and p.paidAt < :end

          and exists (select l.id from Label l

                      where l.purchaseId = p.id and l.code in ('A','B'))

        """;



    @Query(value = "select p.region as region, sum(p.cents) as total " + VISIBLE_PURCHASES

            + " group by p.region order by sum(p.cents) desc, p.region asc",

           countQuery = "select count(distinct p.region) " + VISIBLE_PURCHASES)

    Page<RegionTotalProjection> sumByRegion(

            @Param("owner") String owner,

            @Param("start") long start,

            @Param("end") long end,

            Pageable page);



    interface RegionTotalProjection {

        String getRegion();

        Long getTotal();

    }

}

