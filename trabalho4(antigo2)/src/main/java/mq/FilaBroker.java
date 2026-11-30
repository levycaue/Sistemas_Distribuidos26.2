package mq;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import model.Pedido;

public final class FilaBroker {
    private static final Path ARQUIVO_FILA = Paths.get(
            System.getProperty("fila.path", "pedidos_fila.dat"))
            .toAbsolutePath()
            .normalize();

    private static final Path ARQUIVO_HISTORICO = ARQUIVO_FILA.resolveSibling(
            "historico_" + ARQUIVO_FILA.getFileName().toString());

    private static final Path ARQUIVO_LOCK = ARQUIVO_FILA.resolveSibling(
            ARQUIVO_FILA.getFileName().toString() + ".lock");

    private FilaBroker() {
    }

    public static synchronized void enfileirarPedido(Pedido pedido) throws IOException {
        if (pedido == null) {
            throw new IllegalArgumentException("O pedido é nulo.");
        }

        prepararDiretorio();
        try (FileChannel canal = FileChannel.open(ARQUIVO_LOCK,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = canal.lock()) {
            List<Pedido> pedidos = lerListaArquivo(ARQUIVO_FILA);
            pedidos.add(pedido);
            salvarArquivoAtomico(ARQUIVO_FILA, pedidos);
        }
    }

    public static synchronized boolean processarProximo(Consumer<Pedido> processador)
            throws IOException {
        if (processador == null) {
            throw new IllegalArgumentException("O processador é nulo.");
        }

        prepararDiretorio();
        try (FileChannel canal = FileChannel.open(ARQUIVO_LOCK,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = canal.lock()) {
            List<Pedido> pedidos = lerListaArquivo(ARQUIVO_FILA);
            if (pedidos.isEmpty()) {
                return false;
            }

            Pedido pedido = pedidos.get(0);
            processador.accept(pedido);
            pedidos.remove(0);
            salvarArquivoAtomico(ARQUIVO_FILA, pedidos);

            List<Pedido> historico = lerListaArquivo(ARQUIVO_HISTORICO);
            historico.add(pedido);
            salvarArquivoAtomico(ARQUIVO_HISTORICO, historico);

            return true;
        }
    }

    public static synchronized List<Pedido> listarPedidosNaFila() throws IOException {
        prepararDiretorio();
        try (FileChannel canal = FileChannel.open(ARQUIVO_LOCK,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = canal.lock()) {
            return new ArrayList<>(lerListaArquivo(ARQUIVO_FILA));
        }
    }

    public static synchronized List<Pedido> listarPedidosConsumidos() throws IOException {
        prepararDiretorio();
        try (FileChannel canal = FileChannel.open(ARQUIVO_LOCK,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = canal.lock()) {
            return new ArrayList<>(lerListaArquivo(ARQUIVO_HISTORICO));
        }
    }

    private static void prepararDiretorio() throws IOException {
        Path diretorio = ARQUIVO_FILA.getParent();
        if (diretorio != null) {
            Files.createDirectories(diretorio);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Pedido> lerListaArquivo(Path caminho) throws IOException {
        if (!Files.exists(caminho)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(caminho.toFile()))) {
            Object conteudo = entrada.readObject();
            if (!(conteudo instanceof List<?>)) {
                throw new IOException("O arquivo não contém uma lista de pedidos.");
            }

            List<?> itens = (List<?>) conteudo;
            for (Object item : itens) {
                if (!(item instanceof Pedido)) {
                    throw new IOException("O arquivo contém um item inválido.");
                }
            }
            return (List<Pedido>) itens;
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Não foi possível ler os pedidos", e);
        }
    }

    private static void salvarArquivoAtomico(Path destino, List<Pedido> pedidos) throws IOException {
        Path diretorio = destino.getParent();
        Path temporario = Files.createTempFile(diretorio,
                destino.getFileName().toString(), ".tmp");
        try {
            try (FileOutputStream arquivo = new FileOutputStream(temporario.toFile());
                 ObjectOutputStream saida = new ObjectOutputStream(arquivo)) {
                saida.writeObject(pedidos);
                saida.flush();
                arquivo.getFD().sync();
            }

            try {
                Files.move(temporario, destino,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }
}