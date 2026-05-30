package com.matheussys.budget;

import com.matheussys.budget.domain.Transaction;
import com.matheussys.budget.domain.TransactionType;
import com.matheussys.budget.repository.TransactionRepository;
import com.matheussys.budget.service.TransactionService;
import com.matheussys.budget.web.dto.BalanceResponse;
import com.matheussys.budget.web.dto.TransactionRequest;
import com.matheussys.budget.web.dto.TransactionResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createDefinesCurrentDateWhenDateIsNull() {
        TransactionRequest request = new TransactionRequest(
                "Salario", new BigDecimal("5000.00"), TransactionType.INCOME, "salario", null);
        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create(request);

        assertThat(response.description()).isEqualTo("Salario");
        assertThat(response.type()).isEqualTo(TransactionType.INCOME);
        assertThat(response.date()).isEqualTo(LocalDate.now());
    }

    @Test
    void balanceSubtractsExpenseFromIncome() {
        when(repository.sumByType(TransactionType.INCOME)).thenReturn(new BigDecimal("5000.00"));
        when(repository.sumByType(TransactionType.EXPENSE)).thenReturn(new BigDecimal("1800.00"));

        BalanceResponse balance = transactionService.balance();

        assertThat(balance.totalIncome()).isEqualByComparingTo("5000.00");
        assertThat(balance.totalExpense()).isEqualByComparingTo("1800.00");
        assertThat(balance.balance()).isEqualByComparingTo("3200.00");
    }
}
