package br.com.devstore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Vestuario extends Produto implements Promocional {
    private final String tamanho;
    private final String material;
    private BigDecimal descontoPromocional = BigDecimal.ZERO;

    public Vestuario(int codigo, String nome, BigDecimal precoBase, int quantidade,
                     String tamanho, String material) throws CodigoInvalidoException {
        super(codigo, nome, precoBase, quantidade);
        if (tamanho == null || tamanho.trim().isEmpty()
                || material == null || material.trim().isEmpty()) {
            throw new CodigoInvalidoException("Tamanho e material do vestuário são obrigatórios.");
        }
        this.tamanho = tamanho.trim();
        this.material = material.trim();
    }

    @Override
    public BigDecimal calcularPrecoFinal() {
        return getPrecoBase().multiply(BigDecimal.ONE.subtract(
                descontoPromocional.movePointLeft(2))).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String gerarNotaFiscal() {
        return "Vestuário: " + getNome() + " | Tamanho: " + tamanho + " | Material: "
                + material + " | Preço unitário: R$ " + calcularPrecoFinal().toPlainString();
    }

    @Override
    public void aplicarCupomDesconto(double percentual) {
        if (Double.isNaN(percentual) || Double.isInfinite(percentual)
                || percentual < 0 || percentual > 100) {
            throw new IllegalArgumentException("O desconto deve estar entre 0% e 100%.");
        }
        descontoPromocional = BigDecimal.valueOf(percentual).setScale(2, RoundingMode.HALF_UP);
    }

    public String getTamanho() {
        return tamanho;
    }

    public String getMaterial() {
        return material;
    }

    public BigDecimal getDescontoPromocional() {
        return descontoPromocional;
    }
}
