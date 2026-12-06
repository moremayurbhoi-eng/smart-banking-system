package com.smartbank.repo;

import com.smartbank.model.BankTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findByFromAccountInOrToAccountInOrderByCreatedAtDesc(
        List<String> from, List<String> to, Pageable page);
    List<BankTransaction> findByStatusInOrderByCreatedAtDesc(List<String> statuses);
    List<BankTransaction> findAllByOrderByCreatedAtDesc(Pageable page);

    long countByFromAccountAndCreatedAtAfter(String from, LocalDateTime after);
    boolean existsByFromAccountAndToAccountAndStatusNot(String from, String to, String status);
    long countByStatus(String status);

    @Query("select avg(t.amount) from BankTransaction t where t.fromAccount = :acc and t.type = 'TRANSFER' and t.status <> 'BLOCKED'")
    Double averageSent(@Param("acc") String account);

    @Query("select coalesce(sum(t.amount),0) from BankTransaction t where t.type = 'TRANSFER' and t.status <> 'BLOCKED'")
    BigDecimal transferVolume();
}
