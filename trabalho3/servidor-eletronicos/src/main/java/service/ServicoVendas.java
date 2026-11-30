package service;

import java.util.*;
import model.*;

public class ServicoVendas {
    private final ServicoCatalogo catalogo;
    private final List<Pedido> pedidosConfirmados = new ArrayList<>();

    public ServicoVendas(ServicoCatalogo catalogo) {
        this.catalogo = catalogo;
    }

    public Pedido processarVenda(Vendedor vendedor, int idProduto, int quantidade) {
        Produto prod = catalogo.buscarPorId(idProduto);
        if (prod == null || quantidade <= 0) {
            return null;
        }
        Pedido pedido = new Pedido(vendedor, prod, quantidade, "CONFIRMADO");
        pedidosConfirmados.add(pedido);
        return pedido;
    }

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidosConfirmados);
    }
}
