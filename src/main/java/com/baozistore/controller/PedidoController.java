package com.baozistore.controller;

import com.baozistore.dto.PedidoRequest;
import com.baozistore.model.Cliente;
import com.baozistore.model.Pedido;
import com.baozistore.model.Produto;
import com.baozistore.repository.ClienteRepository;
import com.baozistore.repository.PedidoRepository;
import com.baozistore.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    // POST /pedidos - registra um pedido
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody PedidoRequest req) {
        return preencher(new Pedido(), req)
                .<ResponseEntity<?>>map(p -> ResponseEntity.status(HttpStatus.CREATED).body(pedidoRepository.save(p)))
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body(Map.of("erro", "clienteId ou produtoId inexistente, ou quantidade inválida")));
    }

    // GET /pedidos - lista todos os pedidos
    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    // GET /pedidos/{id} - consulta um pedido pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /pedidos/{id} - atualiza um pedido (opcional)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody PedidoRequest req) {
        Optional<Pedido> existente = pedidoRepository.findById(id);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return preencher(existente.get(), req)
                .<ResponseEntity<?>>map(p -> ResponseEntity.ok(pedidoRepository.save(p)))
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body(Map.of("erro", "clienteId ou produtoId inexistente, ou quantidade inválida")));
    }

    // DELETE /pedidos/{id} - apaga um pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Busca cliente e produto pelos IDs informados e monta o pedido. */
    private Optional<Pedido> preencher(Pedido pedido, PedidoRequest req) {
        if (req.clienteId() == null || req.produtoId() == null
                || req.quantidade() == null || req.quantidade() <= 0) {
            return Optional.empty();
        }
        Optional<Cliente> cliente = clienteRepository.findById(req.clienteId());
        Optional<Produto> produto = produtoRepository.findById(req.produtoId());
        if (cliente.isEmpty() || produto.isEmpty()) {
            return Optional.empty();
        }
        pedido.setCliente(cliente.get());
        pedido.setProduto(produto.get());
        pedido.setQuantidade(req.quantidade());
        return Optional.of(pedido);
    }
}
