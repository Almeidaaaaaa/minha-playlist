package com.minhaplaylist.controller;

import com.minhaplaylist.model.Artista;
import com.minhaplaylist.service.ArtistaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Camada de CONTROLLER: recebe as requisições HTTP e devolve JSON.
 * Não tem regra de negócio, só repassa para o service.
 */
@RestController
@RequestMapping("/artistas")   // todos os endpoints começam com /artistas
public class ArtistaController {

    private final ArtistaService service;

    public ArtistaController(ArtistaService service) {
        this.service = service;
    }

    @GetMapping                       // GET /artistas
    public List<Artista> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")              // GET /artistas/1
    public Artista buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping                      // POST /artistas
    @ResponseStatus(HttpStatus.CREATED)
    public Artista criar(@Valid @RequestBody Artista artista) {
        return service.criar(artista);
    }

    @PutMapping("/{id}")              // PUT /artistas/1
    public Artista atualizar(@PathVariable Long id, @Valid @RequestBody Artista artista) {
        return service.atualizar(id, artista);
    }

    @DeleteMapping("/{id}")           // DELETE /artistas/1
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
