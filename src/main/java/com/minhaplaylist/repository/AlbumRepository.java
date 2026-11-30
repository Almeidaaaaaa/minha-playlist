package com.minhaplaylist.repository;

import com.minhaplaylist.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    // O Spring entende o nome do método e monta o SQL sozinho:
    // "buscar álbuns onde artista.id = ?"
    List<Album> findByArtistaId(Long artistaId);
}
