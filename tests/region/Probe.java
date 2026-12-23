package demo;



import org.hibernate.cfg.Configuration;

import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.*;

import java.util.*;

import org.springframework.web.server.ResponseStatusException;



public class Probe {

    static class Captured extends RuntimeException {}

    public static void main(String[] args) throws Exception {

        int[] calls = {0};

        var controller = new ReportController(new ReportServiceImpl((owner,start,end,page)->{

            calls[0]++;

            assert owner.equals("alice") && start==10 && end==20 && page.getPageSize()==1;

            ReportRepository.RegionTotalProjection row = new ReportRepository.RegionTotalProjection(){

                public String getRegion(){return "East";}

                public Long getTotal(){return 2000L;}

            };

            return new PageImpl<>(List.of(row),page,2);

        }));

        try { controller.listRegionTotals(null,10,20,0,1); throw new AssertionError(); }

        catch(ResponseStatusException ex){assert ex.getStatusCode().value()==401;}

        for(int[] p:new int[][]{{20,10,0,1},{10,20,0,0},{10,20,0,-1},{10,10,0,1},{10,20,-1,1},{10,20,0,101},{10,20,Integer.MAX_VALUE,2}}){

            try {controller.listRegionTotals(()->"alice",p[0],p[1],p[2],p[3]);throw new AssertionError();}

            catch(RegionQuery.InvalidQuery expected){}

        }

        assert calls[0]==0;

        var handler = ReportController.class.getDeclaredMethod("invalidRequest")

                .getAnnotation(org.springframework.web.bind.annotation.ExceptionHandler.class);

        assert Arrays.equals(handler.value(), new Class<?>[]{RegionQuery.InvalidQuery.class});

        new RegionQuery(10,20,0,99);
        new RegionQuery(10,20,0,100);
        var broken = new ReportController((owner, query) -> {
            throw new IllegalArgumentException("Internal failure");
        });
        try {
            broken.listRegionTotals(() -> "alice", 10, 20, 0, 1);
            throw new AssertionError("Internal failure was swallowed");
        } catch (IllegalArgumentException ex) {
            assert ex.getClass() == IllegalArgumentException.class;
            assert "Internal failure".equals(ex.getMessage());
        }

        var r=controller.listRegionTotals(()->"alice",10,20,0,1);

        assert r.total()==2 && r.items().get(0).cents()==2000 && calls[0]==1;

        System.out.println("Service and controller OK");

        var cfg=new Configuration().addAnnotatedClass(Purchase.class).addAnnotatedClass(Label.class)

            .setProperty("hibernate.boot.allow_jdbc_metadata_access","false")

            .setProperty("hibernate.dialect","org.hibernate.dialect.MySQLDialect");

        cfg.setStatementInspector(sql->{System.out.println("SQL:"+sql);throw new Captured();});

        var annotation=ReportRepository.class.getMethod("sumByRegion",String.class,long.class,long.class,Pageable.class).getAnnotation(Query.class);

        try(var sf=cfg.buildSessionFactory()){

            for(String hql:List.of(annotation.value(),annotation.countQuery())){

                try(var em=sf.openSession()){

                    var q=em.createQuery(hql,Object.class).setParameter("owner","alice")

                        .setParameter("start",10L).setParameter("end",20L);

                    if(hql.equals(annotation.value())) q.setFirstResult(1).setMaxResults(1);

                    q.getResultList();

                }catch(Captured expected){}

            }

        }

    }

}

