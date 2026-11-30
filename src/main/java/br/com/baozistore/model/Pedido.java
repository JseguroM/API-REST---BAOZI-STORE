package br.com.baozistore.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Entity
@Table(name="pedidos")
public class Pedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 public Long getId() { return id; }
 @NotNull @ManyToOne(optional=false) @JoinColumn(name="cliente_id")
 private Cliente cliente;
 public Cliente getCliente() { return cliente; }
 public void setCliente(Cliente cliente) { this.cliente=cliente; }
 @NotNull @ManyToOne(optional=false) @JoinColumn(name="produto_id")
 private Produto produto;
 public Produto getProduto() { return produto; }
 public void setProduto(Produto produto) { this.produto=produto; }
 @NotNull @Positive
 private Integer quantidade;
 public Integer getQuantidade() { return quantidade; }
 public void setQuantidade(Integer quantidade) { this.quantidade=quantidade; }
}
