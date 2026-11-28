package com.baozi.store.controller;

import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.model.Produto;
import com.baozi.store.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    /** POST /produtos - cria um produto. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto criar(@Valid @RequestBody Produto produto) {
        produto.setId(null);
        return repository.save(produto);
    }

    /** GET /produtos - lista todos os produtos. */
    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    /** GET /produtos/{id} - consulta por ID. */
    @GetMapping("/{id}")
    public Produto buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    /** PUT /produtos/{id} - atualiza (opcional). */
    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados) {
        Produto existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        existente.setPreco(dados.getPreco());
        existente.setEstoque(dados.getEstoque());
        return repository.save(existente);
    }

    /** DELETE /produtos/{id} - apaga e devolve o registro removido (HTTP 200). */
    @DeleteMapping("/{id}")
    public Produto apagar(@PathVariable Long id) {
        Produto existente = buscarPorId(id);
        repository.delete(existente);
        repository.flush();
        return existente;
    }
}
