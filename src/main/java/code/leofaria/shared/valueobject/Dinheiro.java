package code.leofaria.shared.valueobject;

import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Dinheiro(BigDecimal valor) {

    private static final int ESCALA_PADRAO = 2;
    private static final RoundingMode ARREDONDAMENTO_PADRAO = RoundingMode.HALF_UP;

    public Dinheiro {
        Objects.requireNonNull(valor, "Valor não pode ser nulo");
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor monetário não pode ser negativo: " + valor);
        }
        valor = valor.setScale(ESCALA_PADRAO, ARREDONDAMENTO_PADRAO);
    }

    public static Dinheiro de(double valor) {
        return new Dinheiro(BigDecimal.valueOf(valor));
    }

    public static Dinheiro de(BigDecimal valor) {
        return new Dinheiro(valor);
    }

    public static Dinheiro zero() {
        return new Dinheiro(BigDecimal.ZERO);
    }

    @JsonValue
    public double getValorAsDouble() {
        return valor.doubleValue();
    }

    public Dinheiro somar(Dinheiro outro) {
        return new Dinheiro(this.valor.add(outro.valor));
    }

    public Dinheiro subtrair(Dinheiro outro) {
        BigDecimal resultado = this.valor.subtract(outro.valor);
        if (resultado.compareTo(BigDecimal.ZERO) < 0) {
            return zero(); // Não permite valores negativos
        }
        return new Dinheiro(resultado);
    }

    public Dinheiro multiplicar(BigDecimal fator) {
        return new Dinheiro(this.valor.multiply(fator));
    }

    public Dinheiro multiplicar(double fator) {
        return multiplicar(BigDecimal.valueOf(fator));
    }

    public Dinheiro multiplicar(int fator) {
        return new Dinheiro(this.valor.multiply(BigDecimal.valueOf(fator)));
    }

    public Dinheiro dividir(BigDecimal divisor) {
        return new Dinheiro(this.valor.divide(divisor, ESCALA_PADRAO, ARREDONDAMENTO_PADRAO));
    }

    public Dinheiro dividir(double divisor) {
        return dividir(BigDecimal.valueOf(divisor));
    }

    public Dinheiro dividir(int divisor) {
        return dividir(BigDecimal.valueOf(divisor));
    }

    public boolean maiorQue(Dinheiro outro) {
        return this.valor.compareTo(outro.valor) > 0;
    }

    public boolean menorQue(Dinheiro outro) {
        return this.valor.compareTo(outro.valor) < 0;
    }

    public boolean igualA(Dinheiro outro) {
        return this.valor.compareTo(outro.valor) == 0;
    }

    public double paraDouble() {
        return valor.doubleValue();
    }

    @Override
    public String toString() {
        return String.format("R$ %.2f", valor);
    }
}
