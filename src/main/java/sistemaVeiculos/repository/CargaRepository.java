package sistemaVeiculos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import sistemaVeiculos.Carga;

public interface CargaRepository extends JpaRepository<Carga, String> {

    List<Carga> findAllByOrderByPlacaAsc();

    List<Carga> findByPlacaContainingIgnoreCaseOrderByPlacaAsc(String placa);
}
