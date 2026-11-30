package com.minhaplaylist.service;

import com.minhaplaylist.model.Musica;
import com.minhaplaylist.model.Playlist;
import com.minhaplaylist.repository.PlaylistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlaylistService {

    private final PlaylistRepository repository;
    private final MusicaService musicaService;

    public PlaylistService(PlaylistRepository repository, MusicaService musicaService) {
        this.repository = repository;
        this.musicaService = musicaService;
    }

    public List<Playlist> listar() {
        return repository.findAll();
    }

    public Playlist buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist não encontrada com id " + id));
    }

    public Playlist criar(Playlist playlist) {
        playlist.setId(null);
        playlist.setMusicas(new ArrayList<>()); // começa vazia; músicas entram pelo endpoint próprio
        return repository.save(playlist);
    }

    public Playlist atualizar(Long id, Playlist dados) {
        Playlist existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        return repository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(buscarPorId(id)); // apaga também os vínculos na tabela intermediária
    }

    @Transactional
    public Playlist adicionarMusica(Long playlistId, Long musicaId) {
        Playlist playlist = buscarPorId(playlistId);
        Musica musica = musicaService.buscarPorId(musicaId);

        boolean jaExiste = playlist.getMusicas().stream()
                .anyMatch(m -> m.getId().equals(musicaId));
        if (jaExiste) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Essa música já está na playlist");
        }
        playlist.getMusicas().add(musica);
        return repository.save(playlist);
    }

    @Transactional
    public Playlist removerMusica(Long playlistId, Long musicaId) {
        Playlist playlist = buscarPorId(playlistId);
        boolean removeu = playlist.getMusicas().removeIf(m -> m.getId().equals(musicaId));
        if (!removeu) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Essa música não está na playlist");
        }
        return repository.save(playlist);
    }
}
