package com.minhaplaylist.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade ARTISTA -> vira a tabela "artistas" no MySQL.
 * Um artista possui vários álbuns (1 : N).
 */
@Entity
@Table(name = "artistas")
public class Artista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL gera o id (auto_increment)
    private Long id;

    @NotBlank(message = "O nome do artista é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 60)
    private String paisOrigem;

    @Column(length = 60)
    private String generoPrincipal;

    // "mappedBy" diz que quem manda na relação é o campo "artista" da classe Album.
    // @JsonIgnore evita um loop infinito no JSON (artista -> álbuns -> artista -> ...)
    @OneToMany(mappedBy = "artista")
    @JsonIgnore
    private List<Album> albuns = new ArrayList<>();

    public Artista() { } // o JPA exige um construtor vazio

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getPaisOrigem() { return paisOrigem; }
    public void setPaisOrigem(String paisOrigem) { this.paisOrigem = paisOrigem; }

    public String getGeneroPrincipal() { return generoPrincipal; }
    public void setGeneroPrincipal(String generoPrincipal) { this.generoPrincipal = generoPrincipal; }

    public List<Album> getAlbuns() { return albuns; }
    public void setAlbuns(List<Album> albuns) { this.albuns = albuns; }
}
