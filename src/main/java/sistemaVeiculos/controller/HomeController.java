package sistemaVeiculos.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sistemaVeiculos.Carga;
import sistemaVeiculos.Passeio;
import sistemaVeiculos.service.VeiculoService;

@Controller
public class HomeController {

    private final VeiculoService service;

    public HomeController(VeiculoService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("qtdPasseio", service.contarPasseio());
        model.addAttribute("qtdCarga", service.contarCarga());
        return "index";
    }

    // Busca por placa nos dois tipos de veiculo
    @GetMapping("/buscar")
    public String buscar(@RequestParam(name = "placa", defaultValue = "") String placa, Model model) {
        List<Passeio> passeios = List.of();
        List<Carga> cargas = List.of();

        if (!placa.isBlank()) {
            passeios = service.buscarPasseioPorPlaca(placa);
            cargas = service.buscarCargaPorPlaca(placa);
        }

        model.addAttribute("termo", placa);
        model.addAttribute("passeios", passeios);
        model.addAttribute("cargas", cargas);
        return "busca";
    }
}
