package br.com.paulo.estoque.model;
import jakarta.persistence.*;
// Produto guardado no banco
@Entity public class Produto{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String nome;
 private int quantidade; private int estoqueMinimo;
 protected Produto(){}
 public Produto(String n,int q,int m){nome=n;quantidade=q;estoqueMinimo=m;}
 public Long getId(){return id;} public String getNome(){return nome;}
 public int getQuantidade(){return quantidade;} public int getEstoqueMinimo(){return estoqueMinimo;}
 public void setNome(String n){nome=n;} public void setEstoqueMinimo(int m){estoqueMinimo=m;}
 // Entrada aumenta; saída nunca deixa negativo
 public void movimentar(int delta){int novo=quantidade+delta; if(novo<0) throw new IllegalArgumentException("Estoque insuficiente"); quantidade=novo;}
 public boolean isEstoqueBaixo(){return quantidade<=estoqueMinimo;}
}
