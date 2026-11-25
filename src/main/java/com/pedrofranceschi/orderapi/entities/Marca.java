package com.pedrofranceschi.orderapi.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

@Table(name = "marca")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Marca{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "nome", nullable = false, unique = true)
    private String nome;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Marca marca = (Marca) o;
        return Objects.equals(id, marca.id) && Objects.equals(nome, marca.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome);
    }
}
