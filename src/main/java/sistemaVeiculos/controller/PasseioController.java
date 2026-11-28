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
import sistemaVeiculos.Passeio;
import sistemaVeiculos.VeicExistException;
import sistemaVeiculos.service.VeiculoService;

@Controller
@RequestMapping("/passeio")
public class PasseioController {

    private final VeiculoService service;

    public PasseioController(VeiculoService service) {
        this.service = service;
    }

    // Listar todos
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("veiculos", service.listarPasseio());
        return "passeio/lista";
    }

    // Formulario de cadastro
    @GetMapping("/novo")
    public String novo(Model model) {
        Passeio v = new Passeio();
        v.setPlaca("");
        v.setMarca("");
        v.setModelo("");
        v.setVelocMax(null);
        model.addAttribute("veiculo", v);
        model.addAttribute("modoEdicao", false);
        return "passeio/form";
    }

    // Salvar novo
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("veiculo") Passeio veiculo, Model model, RedirectAttributes ra) {
        try {
            String aviso = service.cadastrarPasseio(veiculo);
            ra.addFlashAttribute("sucesso", "Veículo de passeio cadastrado com sucesso!");
            if (aviso != null) {
                ra.addFlashAttribute("aviso", aviso);
            }
            return "redirect:/passeio";
        } catch (VeicExistException | IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", false);
            return "passeio/form";
        }
    }

    // Detalhes (inclui os resultados dos calculos)
    @GetMapping("/{placa}")
    public String detalhe(@PathVariable String placa, Model model, RedirectAttributes ra) {
        Optional<Passeio> v = service.buscarPasseio(placa);
        if (v.isEmpty()) {
            ra.addFlashAttribute("erro", "Veículo de passeio com a placa " + placa + " não encontrado.");
            return "redirect:/passeio";
        }
        model.addAttribute("v", v.get());
        return "passeio/detalhe";
    }

    // Formulario de edicao
    @GetMapping("/{placa}/editar")
    public String editar(@PathVariable String placa, Model model, RedirectAttributes ra) {
        Optional<Passeio> v = service.buscarPasseio(placa);
        if (v.isEmpty()) {
            ra.addFlashAttribute("erro", "Veículo de passeio com a placa " + placa + " não encontrado.");
            return "redirect:/passeio";
        }
        model.addAttribute("veiculo", v.get());
        model.addAttribute("modoEdicao", true);
        return "passeio/form";
    }

    // Salvar edicao
    @PostMapping("/{placa}/atualizar")
    public String atualizar(@PathVariable String placa, @ModelAttribute("veiculo") Passeio veiculo,
                            Model model, RedirectAttributes ra) {
        veiculo.setPlaca(placa);
        try {
            String aviso = service.atualizarPasseio(veiculo);
            ra.addFlashAttribute("sucesso", "Veículo de passeio atualizado com sucesso!");
            if (aviso != null) {
                ra.addFlashAttribute("aviso", aviso);
            }
            return "redirect:/passeio";
        } catch (IllegalArgumentException | NoSuchElementException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("modoEdicao", true);
            return "passeio/form";
        }
    }

    // Excluir
    @PostMapping("/{placa}/excluir")
    public String excluir(@PathVariable String placa, RedirectAttributes ra) {
        try {
            service.excluirPasseio(placa);
            ra.addFlashAttribute("sucesso", "Veículo de passeio com a placa " + placa + " excluído com sucesso.");
        } catch (NoSuchElementException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/passeio";
    }
}
