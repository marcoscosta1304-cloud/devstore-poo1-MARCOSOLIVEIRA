package br.com.devstore;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

public final class GerenciadorArquivo {
    private final Path arquivo;

    public GerenciadorArquivo(Path arquivo) {
        this.arquivo = arquivo;
    }

    public void salvar(GerenciadorEstoque estoque) throws IOException {
        Path temporario = arquivo.resolveSibling(arquivo.getFileName().toString() + ".tmp");
        try {
            try (BufferedWriter escritor = Files.newBufferedWriter(
                    temporario, StandardCharsets.UTF_8)) {
                for (Produto produto : estoque.getProdutos()) {
                    String nomeCodificado = encode(produto.getNome());
                    if (produto instanceof Vestuario) {
                        Vestuario vestuario = (Vestuario) produto;
                        escritor.write("V|" + produto.getCodigo() + "|" + nomeCodificado + "|"
                                + produto.getPrecoBase().toPlainString() + "|" + produto.getQuantidade()
                                + "|" + encode(vestuario.getTamanho()) + "|" + encode(vestuario.getMaterial())
                                + "|" + vestuario.getDescontoPromocional().toPlainString());
                    } else if (produto instanceof Eletronico) {
                        Eletronico eletronico = (Eletronico) produto;
                        escritor.write("E|" + produto.getCodigo() + "|" + nomeCodificado + "|"
                                + produto.getPrecoBase().toPlainString() + "|" + produto.getQuantidade()
                                + "|" + eletronico.getMesesGarantia());
                    } else {
                        throw new IOException("Tipo de produto não suportado: "
                                + produto.getClass().getName());
                    }
                    escritor.newLine();
                }
            }
            substituirAtomico(temporario);
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporario);
            } catch (IOException falhaAoLimpar) {
                exception.addSuppressed(falhaAoLimpar);
            }
            throw exception;
        }
    }

    public void carregar(GerenciadorEstoque estoque)
            throws IOException, CodigoInvalidoException {
        if (!Files.exists(arquivo)) {
            return;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                try {
                    Produto produto = reconstruirProduto(linha);
                    estoque.adicionarProduto(produto);
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Dados inválidos na linha " + numeroLinha
                            + " de " + arquivo + ".", exception);
                }
            }
        }
    }

    private Produto reconstruirProduto(String linha)
            throws CodigoInvalidoException {
        String[] campos = linha.split("\\|", -1);
        if (campos.length < 3
                || ("V".equals(campos[0]) && campos.length != 8)
                || ("E".equals(campos[0]) && campos.length != 6)
                || (!"V".equals(campos[0]) && !"E".equals(campos[0]))) {
            throw new IllegalArgumentException("Tipo de produto ou número de campos inválido.");
        }
        String nome = new String(Base64.getDecoder().decode(campos[2]), StandardCharsets.UTF_8);
        int codigo = Integer.parseInt(campos[1]);
        BigDecimal preco = new BigDecimal(campos[3]);
        int quantidade = Integer.parseInt(campos[4]);

        if ("V".equals(campos[0]) && campos.length == 8) {
            Vestuario vestuario = new Vestuario(codigo, nome, preco, quantidade,
                    decode(campos[5]), decode(campos[6]));
            vestuario.aplicarCupomDesconto(Double.parseDouble(campos[7]));
            return vestuario;
        }
        if ("E".equals(campos[0]) && campos.length == 6) {
            return new Eletronico(codigo, nome, preco, quantidade,
                    Integer.parseInt(campos[5]));
        }
        throw new IllegalArgumentException("Tipo de produto ou número de campos inválido.");
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private void substituirAtomico(Path temporario) throws IOException {
        try {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static GerenciadorArquivo padrao() {
        return new GerenciadorArquivo(Paths.get("estoque_devstore.txt"));
    }
}
