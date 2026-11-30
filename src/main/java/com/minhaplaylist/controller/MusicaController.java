package com.minhaplaylist.controller;

import com.minhaplaylist.model.Musica;
import com.minhaplaylist.service.MusicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/musicas")
public class MusicaController {

    private final MusicaService service;

    public MusicaController(MusicaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Musica> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Musica buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // GET /musicas/album/1  -> todas as músicas do álbum 1
    @GetMapping("/album/{albumId}")
    public List<Musica> listarPorAlbum(@PathVariable Long albumId) {
        return service.listarPorAlbum(albumId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Musica criar(@Valid @RequestBody Musica musica) {
        return service.criar(musica);
    }

    @PutMapping("/{id}")
    public Musica atualizar(@PathVariable Long id, @Valid @RequestBody Musica musica) {
        return service.atualizar(id, musica);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
