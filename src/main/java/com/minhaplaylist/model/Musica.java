package com.minhaplaylist.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Entidade MUSICA -> tabela "musicas".
 * Muitas músicas pertencem a UM álbum (N : 1).
 */
@Entity
@Table(name = "musicas")
public class Musica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O título da música é obrigatório")
    @Column(nullable = false, length = 150)
    private String titulo;

    // Duração em segundos (ex.: 3 min 30 s = 210)
    private Integer duracaoSegundos;

    // Posição da faixa no álbum (faixa 1, 2, 3...)
    private Integer numeroFaixa;

    @ManyToOne(optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    public Musica() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Integer getDuracaoSegundos() { return duracaoSegundos; }
    public void setDuracaoSegundos(Integer duracaoSegundos) { this.duracaoSegundos = duracaoSegundos; }

    public Integer getNumeroFaixa() { return numeroFaixa; }
    public void setNumeroFaixa(Integer numeroFaixa) { this.numeroFaixa = numeroFaixa; }

    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
}
