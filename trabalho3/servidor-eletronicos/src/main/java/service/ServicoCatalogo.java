package service;

import java.util.*;
import model.*;

public class ServicoCatalogo {
    private final Map<Integer, Produto> catalogo = new HashMap<>();

    public ServicoCatalogo() {
        catalogo.put(1, new Celular(1, "Galaxy S24", 5000.0, "Samsung", 256));
        catalogo.put(2, new Celular(2, "iPhone 15", 5800.0, "Apple", 128));
        catalogo.put(3, new Capa(3, "Capa MagSafe", 150.0, "iPhone 15"));
        catalogo.put(4, new Pelicula(4, "Película Vidro 3D", 45.0, "Vidro Temperado"));
        catalogo.put(5, new PowerBank(5, "PowerBank Turbo", 220.0, 20000));
    }

    public List<Produto> listarTodos() {
        return new ArrayList<>(catalogo.values());
    }

    public Produto buscarPorId(int id) {
        return catalogo.get(id);
    }

    public void adicionarProduto(Produto p) {
        catalogo.put(p.getId(), p);
    }
}
