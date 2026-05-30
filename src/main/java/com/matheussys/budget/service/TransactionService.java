package com.matheussys.budget.service;

import com.matheussys.budget.domain.Transaction;
import com.matheussys.budget.domain.TransactionType;
import com.matheussys.budget.repository.TransactionRepository;
import com.matheussys.budget.web.dto.BalanceResponse;
import com.matheussys.budget.web.dto.TransactionRequest;
import com.matheussys.budget.web.dto.TransactionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        LocalDate date = request.date() != null ? request.date() : LocalDate.now();
        Transaction transaction = new Transaction(
                request.description(),
                request.amount(),
                request.type(),
                request.category(),
                date
        );
        return TransactionResponse.from(repository.save(transaction));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {
        return repository.findAll().stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findRecent() {
        return repository.findTop20ByOrderByDateDescIdDesc().stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(Long id) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transacao nao encontrada: " + id));
        return TransactionResponse.from(transaction);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Transacao nao encontrada: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BalanceResponse balance() {
        BigDecimal income = repository.sumByType(TransactionType.INCOME);
        BigDecimal expense = repository.sumByType(TransactionType.EXPENSE);
        return new BalanceResponse(income, expense, income.subtract(expense));
    }
}
