package sistemaVeiculos.controller;

import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sistemaVeiculos.Carga;
import sistemaVeiculos.VeicExistException;
import sistemaVeiculos.service.VeiculoService;

@Controller
@RequestMapping("/carga")
public class CargaController {

    private final VeiculoService service;

    public CargaController(VeiculoService service) {
        this.service = service;
    }

    // Listar todos
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("veiculos", service.listarCarga());
        return "carga/lista";
    }

    // Formulario de cadastro
    @GetMapping("/novo")
    public String novo(Model model) {
        Carga v = new Carga();
        v.setPlaca("");
        v.setMarca("");
        v.setModelo("");
        v.setVelocMax(null);
        model.addAttribute("veiculo", v);
        model.addAttribute("modoEdicao", false);
        return "carga/form";
    }

    // Salvar novo
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("veiculo") Carga veiculo, Model model, RedirectAttributes ra) {
        try {
            String aviso = service.cadastrarCarga(veiculo);
            ra.addFlashAttribute("sucesso", "Veículo de carga cadastrado com sucesso!");
            if (aviso != null) {
                ra.addFlashAttribute("aviso", aviso);
            }
            return "redirect:/carga";
        } catch (VeicExistException | IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", false);
            return "carga/form";
        }
    }

    // Detalhes (inclui os resultados dos calculos)
    @GetMapping("/{placa}")
    public String detalhe(@PathVariable String placa, Model model, RedirectAttributes ra) {
        Optional<Carga> v = service.buscarCarga(placa);
        if (v.isEmpty()) {
            ra.addFlashAttribute("erro", "Veículo de carga com a placa " + placa + " não encontrado.");
            return "redirect:/carga";
        }
        model.addAttribute("v", v.get());
        return "carga/detalhe";
    }

    // Formulario de edicao
    @GetMapping("/{placa}/editar")
    public String editar(@PathVariable String placa, Model model, RedirectAttributes ra) {
        Optional<Carga> v = service.buscarCarga(placa);
        if (v.isEmpty()) {
            ra.addFlashAttribute("erro", "Veículo de carga com a placa " + placa + " não encontrado.");
            return "redirect:/carga";
        }
        model.addAttribute("veiculo", v.get());
        model.addAttribute("modoEdicao", true);
        return "carga/form";
    }

    // Salvar edicao
    @PostMapping("/{placa}/atualizar")
    public String atualizar(@PathVariable String placa, @ModelAttribute("veiculo") Carga veiculo,
                            Model model, RedirectAttributes ra) {
        veiculo.setPlaca(placa);
        try {
            String aviso = service.atualizarCarga(veiculo);
            ra.addFlashAttribute("sucesso", "Veículo de carga atualizado com sucesso!");
            if (aviso != null) {
                ra.addFlashAttribute("aviso", aviso);
            }
            return "redirect:/carga";
        } catch (IllegalArgumentException | NoSuchElementException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", true);
            return "carga/form";
        }
    }

    // Excluir
    @PostMapping("/{placa}/excluir")
    public String excluir(@PathVariable String placa, RedirectAttributes ra) {
        try {
            service.excluirCarga(placa);
            ra.addFlashAttribute("sucesso", "Veículo de carga com a placa " + placa + " excluído com sucesso.");
        } catch (NoSuchElementException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/carga";
    }
}
