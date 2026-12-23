package demo;

import jakarta.persistence.*;



@Entity

@Table(name = "labels")

public class Label {

    @Id Long id;

    Long purchaseId;

    String code;

}

