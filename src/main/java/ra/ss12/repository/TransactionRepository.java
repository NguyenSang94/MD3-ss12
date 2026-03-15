package ra.ss12.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ra.ss12.model.entity.Transaction;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("""
    SELECT t.supplyId, SUM(t.amount)
    FROM Transaction t
    WHERE t.type='EXPORT' AND t.createdAt >= :start
    GROUP BY t.supplyId
    """)
    List<Object[]> getDailyExport(LocalDate start);

    @Query("""
    SELECT t.supplyId, SUM(t.amount)
    FROM Transaction t
    WHERE t.type='EXPORT'
    GROUP BY t.supplyId
    ORDER BY SUM(t.amount) DESC
    """)
    List<Object[]> getTopExport();
}
