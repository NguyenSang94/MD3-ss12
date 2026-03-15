package ra.ss12.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.ss12.model.entity.Supply;

import java.util.List;

public interface SupplyRepository extends JpaRepository<Supply, Long> {
    List<Supply> findByIsDeletedFalse();
    List<Supply> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name);
}
