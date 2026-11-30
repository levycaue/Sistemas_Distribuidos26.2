package server;

import model.Pedido;
import mq.FilaBroker;

public class ServidorConsumidorFila {
    public static void main(String[] args) {
        ServicoVendasImpl servico = new ServicoVendasImpl();
        System.out.println("SERVIDOR CONSUMIDOR DE FILA (TRABALHO 4)");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                boolean processou = FilaBroker.processarProximo(pedido -> processar(servico, pedido));
                if (!processou) {
                    Thread.sleep(2000); 
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("Falha ao processar pedido; ele continua na fila: "
                        + e.getMessage());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException interrompido) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private static void processar(ServicoVendasImpl servico, Pedido pedido) {
        System.out.println("[PROCESSADOR] Pedido recebido da fila:");
        System.out.println("  -> ID: " + pedido.getIdPedido());

        boolean sucesso = servico.processarVenda(
                pedido.getVendedor(), pedido.getProduto(), pedido.getQuantidade());
        if (!sucesso) {
            throw new IllegalStateException("O serviço de vendas recusou o pedido.");
        }

        System.out.println("[SUCESSO] Pedido processado; será confirmado na fila.\n");
    }
}
