package com.matheussys.budget.service;

import com.matheussys.budget.ai.BudgetTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AssistantService {

    private static final String DEFAULT_CONVERSATION_ID = "default";

    private static final String SYSTEM_PROMPT = """
            Voce e um assistente financeiro pessoal especializado em controle de orcamento.
            Ajude o usuario a registrar receitas e despesas, consultar o saldo e entender seus gastos.
            Sempre que o usuario mencionar um gasto ou um ganho, utilize as ferramentas disponiveis
            para registrar a transacao e confirme o que foi feito de forma clara e objetiva.
            Quando o usuario perguntar sobre o saldo ou as transacoes, utilize as ferramentas para
            obter os dados reais antes de responder. Responda sempre em portugues do Brasil e use
            valores em reais.
            """;

    private final ChatClient chatClient;

    public AssistantService(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, BudgetTools budgetTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(budgetTools)
                .build();
    }

    public String chat(String conversationId, String message) {
        String resolvedConversationId = StringUtils.hasText(conversationId) ? conversationId : DEFAULT_CONVERSATION_ID;
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, resolvedConversationId))
                .call()
                .content();
    }
}
