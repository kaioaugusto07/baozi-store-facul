package com.baozi.store.controller;

import com.baozi.store.dto.PedidoRequest;
import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.exception.RegraDeNegocioException;
import com.baozi.store.model.Cliente;
import com.baozi.store.model.Pedido;
import com.baozi.store.model.Produto;
import com.baozi.store.repository.ClienteRepository;
import com.baozi.store.repository.PedidoRepository;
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
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    /** POST /pedidos - registra um pedido (um cliente, um produto, uma quantidade). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido criar(@Valid @RequestBody PedidoRequest request) {
        Pedido pedido = new Pedido();
        preencher(pedido, request);
        return pedidoRepository.save(pedido);
    }

    /** GET /pedidos - lista todos os pedidos. */
    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    /** GET /pedidos/{id} - consulta por ID. */
    @GetMapping("/{id}")
    public Pedido buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    /** PUT /pedidos/{id} - atualiza (opcional). */
    @PutMapping("/{id}")
    public Pedido atualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest request) {
        Pedido existente = buscarPorId(id);
        preencher(existente, request);
        return pedidoRepository.save(existente);
    }

    /** DELETE /pedidos/{id} - apaga e devolve o registro removido (HTTP 200). */
    @DeleteMapping("/{id}")
    public Pedido apagar(@PathVariable Long id) {
        Pedido existente = buscarPorId(id);
        pedidoRepository.delete(existente);
        return existente;
    }

    private void preencher(Pedido pedido, PedidoRequest request) {
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", request.getClienteId()));
        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", request.getProdutoId()));

        if (!Boolean.TRUE.equals(produto.getEstoque())) {
            throw new RegraDeNegocioException(
                    "O produto \"" + produto.getNome() + "\" está sem estoque e não pode ser vendido");
        }

        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(request.getQuantidade());
    }
}
