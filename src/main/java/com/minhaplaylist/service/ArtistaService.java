package com.minhaplaylist.service;

import com.minhaplaylist.model.Artista;
import com.minhaplaylist.repository.ArtistaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Camada de SERVIÇO: aqui ficam as regras de negócio.
 * O controller chama o service, e o service chama o repository.
 */
@Service
public class ArtistaService {

    private final ArtistaRepository repository;

    // Injeção de dependência: o Spring entrega o repository pronto para uso
    public ArtistaService(ArtistaRepository repository) {
        this.repository = repository;
    }

    public List<Artista> listar() {
        return repository.findAll();
    }

    public Artista buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Artista não encontrado com id " + id));
    }

    public Artista criar(Artista artista) {
        artista.setId(null); // garante que será um INSERT novo
        return repository.save(artista);
    }

    public Artista atualizar(Long id, Artista dados) {
        Artista existente = buscarPorId(id); // lança 404 se não existir
        existente.setNome(dados.getNome());
        existente.setPaisOrigem(dados.getPaisOrigem());
        existente.setGeneroPrincipal(dados.getGeneroPrincipal());
        return repository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Artista artista = buscarPorId(id);
        // Regra de negócio: não apagar artista que ainda tem álbuns
        if (!artista.getAlbuns().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível excluir: o artista ainda possui álbuns cadastrados");
        }
        repository.delete(artista);
    }
}
