package br.com.baozistore.controller;
import br.com.baozistore.model.*;
import br.com.baozistore.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
@RestController
@RequestMapping("/pedidos")
public class PedidoController {
 private final PedidoRepository repo;
 private final ClienteRepository clientes; private final ProdutoRepository produtos;
 public PedidoController(PedidoRepository repo, ClienteRepository clientes, ProdutoRepository produtos) { this.repo=repo; this.clientes=clientes; this.produtos=produtos; }
 public record Entrada(@NotNull Long clienteId,@NotNull Long produtoId,@NotNull @Positive Integer quantidade) {}

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public Pedido criar(@Valid @RequestBody Entrada entrada) {
 Cliente cliente=clientes.findById(entrada.clienteId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente não encontrado"));
 Produto produto=produtos.findById(entrada.produtoId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Produto não encontrado"));
 if (!Boolean.TRUE.equals(produto.getEstoque())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Produto indisponível");
 Pedido pedido=new Pedido(); pedido.setCliente(cliente); pedido.setProduto(produto); pedido.setQuantidade(entrada.quantidade());
 return repo.save(pedido);
 }
 @GetMapping public List<Pedido> listar() { return repo.findAll(); }
 @GetMapping("/{id}") public Pedido consultar(@PathVariable Long id) { return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro não encontrado")); }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void excluir(@PathVariable Long id) {
 Pedido registro=consultar(id);
 try { repo.delete(registro); repo.flush(); } catch(DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Registro vinculado a outro registro"); }
 }
}
