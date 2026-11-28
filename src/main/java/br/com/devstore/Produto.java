package br.com.devstore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Produto implements Vendavel {
    private final int codigo;
    private final String nome;
    private final BigDecimal precoBase;
    private int quantidade;

    protected Produto(int codigo, String nome, BigDecimal precoBase, int quantidade)
            throws CodigoInvalidoException {
        if (codigo <= 0) {
            throw new CodigoInvalidoException("O código do produto deve ser maior que zero.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new CodigoInvalidoException("O nome do produto é obrigatório.");
        }
        if (precoBase == null || precoBase.signum() <= 0) {
            throw new CodigoInvalidoException("O preço deve ser maior que zero.");
        }
        if (quantidade < 0) {
            throw new CodigoInvalidoException("A quantidade em estoque não pode ser negativa.");
        }
        try {
            this.precoBase = precoBase.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new CodigoInvalidoException("O preço pode ter no máximo duas casas decimais.");
        }

        this.codigo = codigo;
        this.nome = nome.trim();
        this.quantidade = quantidade;
    }

    public abstract BigDecimal calcularPrecoFinal();

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public int getQuantidade() {
        return quantidade;
    }

    protected void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public void adicionarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade de entrada deve ser maior que zero.");
        }
        setQuantidade(Math.addExact(this.quantidade, quantidade));
    }

    public void baixarEstoque(int quantidade) throws EstoqueEsgotadoException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade da venda deve ser maior que zero.");
        }
        if (quantidade > this.quantidade) {
            throw new EstoqueEsgotadoException("Estoque insuficiente para " + nome + ". Disponível: "
                    + this.quantidade + ".");
        }
        setQuantidade(this.quantidade - quantidade);
    }

    @Override
    public abstract String gerarNotaFiscal();
}
