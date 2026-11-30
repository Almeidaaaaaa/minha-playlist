package com.minhaplaylist.repository;

import com.minhaplaylist.model.Musica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MusicaRepository extends JpaRepository<Musica, Long> {

    // "buscar músicas onde album.id = ?" (ordenadas pelo número da faixa)
    List<Musica> findByAlbumIdOrderByNumeroFaixa(Long albumId);
}
