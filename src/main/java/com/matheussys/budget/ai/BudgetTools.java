package com.matheussys.budget.ai;

import com.matheussys.budget.domain.TransactionType;
import com.matheussys.budget.service.TransactionService;
import com.matheussys.budget.web.dto.BalanceResponse;
import com.matheussys.budget.web.dto.TransactionRequest;
import com.matheussys.budget.web.dto.TransactionResponse;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BudgetTools {

    private final TransactionService transactionService;

    public BudgetTools(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Tool(description = "Registra uma nova transacao financeira no orcamento do usuario, podendo ser receita ou despesa")
    public TransactionResponse registrarTransacao(
            @ToolParam(description = "Descricao curta da transacao") String descricao,
            @ToolParam(description = "Valor da transacao em reais, sempre positivo") BigDecimal valor,
            @ToolParam(description = "Tipo da transacao: INCOME para receita ou EXPENSE para despesa") TransactionType tipo,
            @ToolParam(description = "Categoria da transacao, por exemplo alimentacao, transporte ou salario") String categoria) {
        return transactionService.create(new TransactionRequest(descricao, valor, tipo, categoria, null));
    }

    @Tool(description = "Consulta o saldo atual do orcamento, retornando total de receitas, total de despesas e o saldo")
    public BalanceResponse consultarSaldo() {
        return transactionService.balance();
    }

    @Tool(description = "Lista as transacoes financeiras mais recentes do usuario")
    public List<TransactionResponse> listarTransacoesRecentes() {
        return transactionService.findRecent();
    }
}
