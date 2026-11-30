package com.minhaplaylist.repository;

import com.minhaplaylist.model.Artista;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Basta estender JpaRepository<Entidade, TipoDoId> e já ganhamos
 * findAll(), findById(), save(), deleteById() etc. SEM escrever SQL.
 */
public interface ArtistaRepository extends JpaRepository<Artista, Long> {
}
