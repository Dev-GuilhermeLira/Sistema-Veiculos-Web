package sistemaVeiculos;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

// @MappedSuperclass: os campos abaixo viram colunas nas tabelas de Passeio e de Carga
@MappedSuperclass
public abstract class Veiculo {

    // A placa e a chave primaria (nao existem duas placas iguais)
    @Id
    @Column(name = "placa", length = 10)
    private String placa;

    @Column(name = "marca", nullable = false, length = 50)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 50)
    private String modelo;

    @Column(name = "cor", nullable = false, length = 50)
    private String cor;

    @Column(name = "veloc_max", nullable = false)
    private Float velocMax;

    @Column(name = "qtd_rodas", nullable = false)
    private int qtdRodas;

    @Embedded
    private Motor motor;

    public Veiculo() {
        this.placa = " ";
        this.marca = " ";
        this.modelo = " ";
        this.cor = "";
        this.velocMax = 0f;
        this.qtdRodas = 0;
        this.motor = new Motor();
    }

    public Veiculo(String placa, String marca, String modelo, String cor, float velocMax, int qtdRodas, int qtdPist, int potencia) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.cor = cor;
        this.velocMax = velocMax;
        this.qtdRodas = qtdRodas;
        this.motor = new Motor(qtdPist, potencia);
    }

    public String getPlaca() {
        return placa;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCor() {
        return cor;
    }

    public Float getVelocMax() {
        return velocMax;
    }

    public int getQtdRodas() {
        return qtdRodas;
    }

    public Motor getMotor() {
        return motor;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public void setVelocMax(Float velocMax) {
        this.velocMax = velocMax;
    }

    public void setQtdRodas(int qtdRodas) {
        this.qtdRodas = qtdRodas;
    }

    // Antes se chamava motor(Motor); renomeado para setMotor para o Spring/Thymeleaf conseguir preencher
    public void setMotor(Motor motor) {
        this.motor = motor;
    }

    @Override
    public String toString() {
        return "\n Veiculo: \n" +
                "  Placa: " + placa + "\n" +
                "  Marca: " + marca + "\n" +
                "  Modelo: " + modelo + "\n" +
                "  Cor: " + cor + "\n" +
                "  VelocMax: " + String.format("%,.2f", velocMax) + " Km/h\n" +
                "  Qtd Rodas: " + qtdRodas + "\n\n" +
                motor.toString();
    }

    public abstract float calcVel(float velocMax);
}
