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
@RequestMapping("/produtos")
public class ProdutoController {
 private final ProdutoRepository repo;
 public ProdutoController(ProdutoRepository repo) { this.repo=repo; }

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public Produto criar(@Valid @RequestBody Produto entrada) {
 return repo.save(entrada);
 }
 @GetMapping public List<Produto> listar() { return repo.findAll(); }
 @GetMapping("/{id}") public Produto consultar(@PathVariable Long id) { return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro não encontrado")); }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void excluir(@PathVariable Long id) {
 Produto registro=consultar(id);
 try { repo.delete(registro); repo.flush(); } catch(DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Registro vinculado a outro registro"); }
 }
}
