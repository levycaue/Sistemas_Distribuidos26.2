package model;

import java.util.UUID;

public class Pedido {
    private String idPedido;
    private Vendedor vendedor;
    private Produto produto;
    private int quantidade;
    private double valorTotal;
    private String status;

    public Pedido() {}

    public Pedido(Vendedor vendedor, Produto produto, int quantidade, String status) {
        this.idPedido = UUID.randomUUID().toString();
        this.vendedor = vendedor;
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorTotal = produto.getPreco() * quantidade;
        this.status = status;
    }

    public String getIdPedido() { return idPedido; }
    public Vendedor getVendedor() { return vendedor; }
    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public double getValorTotal() { return valorTotal; }
    public String getStatus() { return status; }
}
