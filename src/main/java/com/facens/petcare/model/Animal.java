package com.facens.petcare.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "animais")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String especie;

    @Column(nullable = false)
    private String raca;

    private LocalDate dataNascimento;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id", nullable = false, unique = true)
    private Tutor tutor;

    @OneToOne(mappedBy = "animal", cascade = CascadeType.ALL)
    private Prontuario prontuario;

    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL)
    private List<Vacinacao> vacinacoes = new ArrayList<>();

}
