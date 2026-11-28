package sistemaVeiculos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import sistemaVeiculos.Passeio;

// O Spring Data cria save, findById, existsById, deleteById, count... sozinho
public interface PasseioRepository extends JpaRepository<Passeio, String> {

    List<Passeio> findAllByOrderByPlacaAsc();

    List<Passeio> findByPlacaContainingIgnoreCaseOrderByPlacaAsc(String placa);
}
