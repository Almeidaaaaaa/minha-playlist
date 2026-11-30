package com.minhaplaylist.service;

import com.minhaplaylist.model.Album;
import com.minhaplaylist.model.Artista;
import com.minhaplaylist.repository.AlbumRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AlbumService {

    private final AlbumRepository repository;
    private final ArtistaService artistaService;

    public AlbumService(AlbumRepository repository, ArtistaService artistaService) {
        this.repository = repository;
        this.artistaService = artistaService;
    }

    public List<Album> listar() {
        return repository.findAll();
    }

    public List<Album> listarPorArtista(Long artistaId) {
        artistaService.buscarPorId(artistaId); // garante que o artista existe
        return repository.findByArtistaId(artistaId);
    }

    public Album buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Álbum não encontrado com id " + id));
    }

    public Album criar(Album album) {
        album.setId(null);
        album.setArtista(resolverArtista(album));
        return repository.save(album);
    }

    public Album atualizar(Long id, Album dados) {
        Album existente = buscarPorId(id);
        existente.setTitulo(dados.getTitulo());
        existente.setAnoLancamento(dados.getAnoLancamento());
        existente.setArtista(resolverArtista(dados));
        return repository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Album album = buscarPorId(id);
        if (!album.getMusicas().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir: o álbum ainda possui músicas cadastradas");
        }
        repository.delete(album);
    }

    // Confere se o JSON veio com {"artista": {"id": X}} e se esse artista existe
    private Artista resolverArtista(Album album) {
        if (album.getArtista() == null || album.getArtista().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o artista: \"artista\": {\"id\": 1}");
        }
        return artistaService.buscarPorId(album.getArtista().getId());
    }
}
