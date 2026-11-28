package com.baozi.store.controller;

import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.model.Cliente;
import com.baozi.store.repository.ClienteRepository;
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
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository repository;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    /** POST /clientes - cria um cliente. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente criar(@Valid @RequestBody Cliente cliente) {
        cliente.setId(null);
        return repository.save(cliente);
    }

    /** GET /clientes - lista todos os clientes. */
    @GetMapping
    public List<Cliente> listar() {
        return repository.findAll();
    }

    /** GET /clientes/{id} - consulta por ID. */
    @GetMapping("/{id}")
    public Cliente buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    /** PUT /clientes/{id} - atualiza (opcional). */
    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody Cliente dados) {
        Cliente existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        if (dados.getClienteDesde() != null) {
            existente.setClienteDesde(dados.getClienteDesde());
        }
        return repository.save(existente);
    }

    /** DELETE /clientes/{id} - apaga e devolve o registro removido (HTTP 200). */
    @DeleteMapping("/{id}")
    public Cliente apagar(@PathVariable Long id) {
        Cliente existente = buscarPorId(id);
        repository.delete(existente);
        repository.flush();
        return existente;
    }
}
