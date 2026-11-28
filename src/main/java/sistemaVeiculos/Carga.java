package sistemaVeiculos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.lang.reflect.Field;

// @Entity + @Table: esta classe vira a tabela veiculo_carga
// (o "final" foi removido, pois o Hibernate trabalha melhor com entidades nao finais)
@Entity
@Table(name = "veiculo_carga")
public class Carga extends Veiculo implements Calc {

    @Column(name = "carga_max", nullable = false)
    private int cargaMax;

    @Column(name = "tara", nullable = false)
    private int tara;

    public Carga() {
        this.cargaMax = 0;
        this.tara = 0;
    }

    public Carga(String placa, String marca, String modelo, String cor, float velocMax, int qtdRodas, int qtdPist, int potencia, int cargaMax, int tara) {
        super(placa, marca, modelo, cor, velocMax, qtdRodas, qtdPist, potencia);
        this.cargaMax = cargaMax;
        this.tara = tara;
    }

    public int getCargaMax() {
        return cargaMax;
    }

    public int getTara() {
        return tara;
    }

    public void setCargaMax(int cargaMax) {
        this.cargaMax = cargaMax;
    }

    public void setTara(int tara) {
        this.tara = tara;
    }

    @Override
    public float calcVel(float velocMax) {
        return this.getVelocMax() * 100000;
    }

    @Override
    public int calcular() {
        return somarNumericos(this);
    }

    private int somarNumericos(Object obj) {
        int total = 0;

        if (obj == null) return 0;

        Class<?> classe = obj.getClass();

        while (classe != null) {
            Field[] campos = classe.getDeclaredFields();

            for (Field campo : campos) {
                try {
                    campo.setAccessible(true);
                    Object valor = campo.get(obj);

                    if (valor == null) continue;

                    if (isNumerico(campo.getType())) {
                        total += ((Number) valor).intValue();
                    } else if (!campo.getType().isPrimitive() &&
                            campo.getType() != String.class) {

                        total += somarNumericos(valor);
                    }

                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }

            classe = classe.getSuperclass();
        }

        return total;
    }

    private boolean isNumerico(Class<?> tipo) {
        return tipo == int.class || tipo == float.class ||
                Number.class.isAssignableFrom(tipo);
    }

    @Override
    public String toString() {
        return super.toString() + "\n\n Dados do Veiculo de Carga: " +
                "\n  Carga Maxima: " + cargaMax + " Kg" +
                "\n  Tara: " + tara + " Kg" +
                "\n  Velocidade em Cm/h: " + String.format("%,.2f", calcVel(getVelocMax())) + " Cm/h\n" +
                "\n  Soma de todos os valores contidos nos atributos numericos: " + calcular();
    }
}
