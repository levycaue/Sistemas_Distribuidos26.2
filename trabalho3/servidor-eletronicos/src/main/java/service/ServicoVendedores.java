package service;

import java.util.*;
import model.Vendedor;

public class ServicoVendedores {
    private final Map<Integer, Vendedor> vendedores = new HashMap<>();

    public ServicoVendedores() {
        vendedores.put(1, new Vendedor(1, "Levy"));
        vendedores.put(2, new Vendedor(2, "Carlos"));
    }

    public Vendedor registrarOuBuscar(int id, String nome) {
        Vendedor v = vendedores.get(id);
        if (v == null) {
            v = new Vendedor(id, nome);
            vendedores.put(id, v);
        }
        return v;
    }

    public List<Vendedor> listarVendedores() {
        return new ArrayList<>(vendedores.values());
    }
}
