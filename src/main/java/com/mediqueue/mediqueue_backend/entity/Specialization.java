package com.mediqueue.mediqueue_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="specializatios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Specialization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false,unique=true)
    private String name;

}
