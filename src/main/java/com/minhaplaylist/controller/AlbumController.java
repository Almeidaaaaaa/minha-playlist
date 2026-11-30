package com.minhaplaylist.controller;

import com.minhaplaylist.model.Album;
import com.minhaplaylist.service.AlbumService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/albuns")
public class AlbumController {

    private final AlbumService service;

    public AlbumController(AlbumService service) {
        this.service = service;
    }

    @GetMapping
    public List<Album> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Album buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // GET /albuns/artista/1  -> todos os álbuns do artista 1
    @GetMapping("/artista/{artistaId}")
    public List<Album> listarPorArtista(@PathVariable Long artistaId) {
        return service.listarPorArtista(artistaId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Album criar(@Valid @RequestBody Album album) {
        return service.criar(album);
    }

    @PutMapping("/{id}")
    public Album atualizar(@PathVariable Long id, @Valid @RequestBody Album album) {
        return service.atualizar(id, album);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
