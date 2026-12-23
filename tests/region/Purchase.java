package demo;

import jakarta.persistence.*;



@Entity

@Table(name = "purchases")

public class Purchase {

    @Id Long id;

    String ownerKey;

    @Column(nullable = false) String region;

    long paidAt;

    long cents;

    boolean deleted;

}

