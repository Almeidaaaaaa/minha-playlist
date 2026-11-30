package com.minhaplaylist.controller;

import com.minhaplaylist.model.Playlist;
import com.minhaplaylist.service.PlaylistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlists")
public class PlaylistController {

    private final PlaylistService service;

    public PlaylistController(PlaylistService service) {
        this.service = service;
    }

    @GetMapping
    public List<Playlist> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Playlist buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Playlist criar(@Valid @RequestBody Playlist playlist) {
        return service.criar(playlist);
    }

    @PutMapping("/{id}")
    public Playlist atualizar(@PathVariable Long id, @Valid @RequestBody Playlist playlist) {
        return service.atualizar(id, playlist);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }

    // POST /playlists/1/musicas/5  -> adiciona a música 5 na playlist 1
    @PostMapping("/{id}/musicas/{musicaId}")
    public Playlist adicionarMusica(@PathVariable Long id, @PathVariable Long musicaId) {
        return service.adicionarMusica(id, musicaId);
    }

    // DELETE /playlists/1/musicas/5  -> remove a música 5 da playlist 1
    @DeleteMapping("/{id}/musicas/{musicaId}")
    public Playlist removerMusica(@PathVariable Long id, @PathVariable Long musicaId) {
        return service.removerMusica(id, musicaId);
    }
}
