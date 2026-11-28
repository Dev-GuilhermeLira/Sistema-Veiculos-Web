package sistemaVeiculos.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sistemaVeiculos.Carga;
import sistemaVeiculos.Passeio;
import sistemaVeiculos.VeicExistException;
import sistemaVeiculos.VelocException;
import sistemaVeiculos.Veiculo;
import sistemaVeiculos.repository.CargaRepository;
import sistemaVeiculos.repository.PasseioRepository;

// Aqui ficam as regras que antes estavam no Teste.java (placa duplicada, limite de velocidade...)
@Service
public class VeiculoService {

    private static final float VEL_MIN = 80f;
    private static final float VEL_MAX = 110f;
    private static final float VEL_PADRAO_PASSEIO = 100f;
    private static final float VEL_PADRAO_CARGA = 90f;

    private final PasseioRepository passeioRepo;
    private final CargaRepository cargaRepo;

    public VeiculoService(PasseioRepository passeioRepo, CargaRepository cargaRepo) {
        this.passeioRepo = passeioRepo;
        this.cargaRepo = cargaRepo;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<Passeio> listarPasseio() {
        return passeioRepo.findAllByOrderByPlacaAsc();
    }

    @Transactional(readOnly = true)
    public List<Carga> listarCarga() {
        return cargaRepo.findAllByOrderByPlacaAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Passeio> buscarPasseio(String placa) {
        return passeioRepo.findById(normalizarPlaca(placa));
    }

    @Transactional(readOnly = true)
    public Optional<Carga> buscarCarga(String placa) {
        return cargaRepo.findById(normalizarPlaca(placa));
    }

    @Transactional(readOnly = true)
    public List<Passeio> buscarPasseioPorPlaca(String trecho) {
        return passeioRepo.findByPlacaContainingIgnoreCaseOrderByPlacaAsc(trecho.trim());
    }

    @Transactional(readOnly = true)
    public List<Carga> buscarCargaPorPlaca(String trecho) {
        return cargaRepo.findByPlacaContainingIgnoreCaseOrderByPlacaAsc(trecho.trim());
    }

    @Transactional(readOnly = true)
    public long contarPasseio() {
        return passeioRepo.count();
    }

    @Transactional(readOnly = true)
    public long contarCarga() {
        return cargaRepo.count();
    }

    // ---------- Cadastro ----------
    // Retornam uma mensagem de aviso (velocidade ajustada) ou null se nao houve ajuste

    @Transactional
    public String cadastrarPasseio(Passeio v) throws VeicExistException {
        prepararCampos(v);
        if (placaExiste(v.getPlaca())) {
            throw new VeicExistException("Já existe um veículo com a placa " + v.getPlaca() + ".");
        }
        String aviso = ajustarVelocidade(v, VEL_PADRAO_PASSEIO);
        passeioRepo.save(v);
        return aviso;
    }

    @Transactional
    public String cadastrarCarga(Carga v) throws VeicExistException {
        prepararCampos(v);
        if (placaExiste(v.getPlaca())) {
            throw new VeicExistException("Já existe um veículo com a placa " + v.getPlaca() + ".");
        }
        String aviso = ajustarVelocidade(v, VEL_PADRAO_CARGA);
        cargaRepo.save(v);
        return aviso;
    }

    // ---------- Edicao ----------

    @Transactional
    public String atualizarPasseio(Passeio v) {
        prepararCampos(v);
        if (!passeioRepo.existsById(v.getPlaca())) {
            throw new NoSuchElementException("Veículo de passeio com a placa " + v.getPlaca() + " não encontrado.");
        }
        String aviso = ajustarVelocidade(v, VEL_PADRAO_PASSEIO);
        passeioRepo.save(v);
        return aviso;
    }

    @Transactional
    public String atualizarCarga(Carga v) {
        prepararCampos(v);
        if (!cargaRepo.existsById(v.getPlaca())) {
            throw new NoSuchElementException("Veículo de carga com a placa " + v.getPlaca() + " não encontrado.");
        }
        String aviso = ajustarVelocidade(v, VEL_PADRAO_CARGA);
        cargaRepo.save(v);
        return aviso;
    }

    // ---------- Exclusao ----------

    @Transactional
    public void excluirPasseio(String placa) {
        String p = normalizarPlaca(placa);
        if (!passeioRepo.existsById(p)) {
            throw new NoSuchElementException("Veículo de passeio com a placa " + p + " não encontrado.");
        }
        passeioRepo.deleteById(p);
    }

    @Transactional
    public void excluirCarga(String placa) {
        String p = normalizarPlaca(placa);
        if (!cargaRepo.existsById(p)) {
            throw new NoSuchElementException("Veículo de carga com a placa " + p + " não encontrado.");
        }
        cargaRepo.deleteById(p);
    }

    // ---------- Regras internas ----------

    // A placa nao pode se repetir entre Passeio e Carga (igual ao placaExiste do Teste.java)
    private boolean placaExiste(String placa) {
        return passeioRepo.existsById(placa) || cargaRepo.existsById(placa);
    }

    private String normalizarPlaca(String placa) {
        return placa == null ? "" : placa.trim().toUpperCase();
    }

    private String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private void prepararCampos(Veiculo v) {
        v.setPlaca(normalizarPlaca(v.getPlaca()));
        v.setMarca(limpar(v.getMarca()));
        v.setModelo(limpar(v.getModelo()));
        v.setCor(limpar(v.getCor()));

        if (v.getPlaca().isEmpty()) {
            throw new IllegalArgumentException("Informe a placa do veículo.");
        }
        if (v.getMarca().isEmpty() || v.getModelo().isEmpty() || v.getCor().isEmpty()) {
            throw new IllegalArgumentException("Preencha marca, modelo e cor do veículo.");
        }
    }

    private void validarVelocidade(Float velocMax) throws VelocException {
        if (velocMax == null || velocMax < VEL_MIN || velocMax > VEL_MAX) {
            throw new VelocException("A velocidade máxima está fora dos limites brasileiros ("
                    + (int) VEL_MIN + " a " + (int) VEL_MAX + " km/h).");
        }
    }

    // Mesma regra do Teste.java: velocidade invalida vira o valor padrao e o usuario e avisado
    private String ajustarVelocidade(Veiculo v, float padrao) {
        try {
            validarVelocidade(v.getVelocMax());
            return null;
        } catch (VelocException e) {
            v.setVelocMax(padrao);
            return e.getMessage() + " Foi atribuído o valor de " + (int) padrao + " km/h.";
        }
    }
}
