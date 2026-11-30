package com.minhaplaylist.service;

import com.minhaplaylist.model.Album;
import com.minhaplaylist.model.Musica;
import com.minhaplaylist.repository.MusicaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MusicaService {

    private final MusicaRepository repository;
    private final AlbumService albumService;

    public MusicaService(MusicaRepository repository, AlbumService albumService) {
        this.repository = repository;
        this.albumService = albumService;
    }

    public List<Musica> listar() {
        return repository.findAll();
    }

    public List<Musica> listarPorAlbum(Long albumId) {
        albumService.buscarPorId(albumId);
        return repository.findByAlbumIdOrderByNumeroFaixa(albumId);
    }

    public Musica buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Música não encontrada com id " + id));
    }

    public Musica criar(Musica musica) {
        musica.setId(null);
        musica.setAlbum(resolverAlbum(musica));
        validarDuracao(musica);
        return repository.save(musica);
    }

    public Musica atualizar(Long id, Musica dados) {
        Musica existente = buscarPorId(id);
        validarDuracao(dados);
        existente.setTitulo(dados.getTitulo());
        existente.setDuracaoSegundos(dados.getDuracaoSegundos());
        existente.setNumeroFaixa(dados.getNumeroFaixa());
        existente.setAlbum(resolverAlbum(dados));
        return repository.save(existente);
    }

    public void deletar(Long id) {
        // Se a música estiver em alguma playlist, o MySQL bloqueia e o
        // GlobalExceptionHandler devolve um erro 409 amigável.
        repository.delete(buscarPorId(id));
    }

    private Album resolverAlbum(Musica musica) {
        if (musica.getAlbum() == null || musica.getAlbum().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o álbum: \"album\": {\"id\": 1}");
        }
        return albumService.buscarPorId(musica.getAlbum().getId());
    }

    // Regra de negócio: duração, se informada, precisa ser positiva
    private void validarDuracao(Musica musica) {
        if (musica.getDuracaoSegundos() != null && musica.getDuracaoSegundos() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A duração da música deve ser maior que zero");
        }
    }
}
