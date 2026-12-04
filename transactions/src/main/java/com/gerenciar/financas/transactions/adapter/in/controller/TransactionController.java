package com.gerenciar.financas.transactions.adapter.in.controller;

import com.gerenciar.financas.transactions.adapter.in.dto.CreatePurchaseRequest;
import com.gerenciar.financas.transactions.adapter.in.dto.CreateTransactionRequest;
import com.gerenciar.financas.transactions.adapter.in.dto.CreateTransferRequest;
import com.gerenciar.financas.transactions.adapter.in.dto.TransactionResponse;
import com.gerenciar.financas.transactions.adapter.in.report.TransactionCsvReportGenerator;
import com.gerenciar.financas.transactions.application.model.ExpenseAnalytics;
import com.gerenciar.financas.transactions.application.port.in.CreateTransactionUseCase;
import com.gerenciar.financas.transactions.application.port.in.ExpenseAnalyticsUseCase;
import com.gerenciar.financas.transactions.application.port.in.FindTransactionUseCase;
import com.gerenciar.financas.transactions.core.enums.TransactionType;
import com.gerenciar.financas.transactions.core.exception.TransactionNotFoundException;
import com.gerenciar.financas.transactions.core.model.Transaction;
import com.gerenciar.financas.transactions.infrastructure.security.AuthenticatedUser;

import io.swagger.v3.oas.annotations.Operation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionController.class);

    private final CreateTransactionUseCase createTransactionUseCase;
    private final FindTransactionUseCase findTransactionUseCase;
    private final ExpenseAnalyticsUseCase expenseAnalyticsUseCase;

    public TransactionController(
            CreateTransactionUseCase createTransactionUseCase,
            FindTransactionUseCase findTransactionUseCase,
            ExpenseAnalyticsUseCase expenseAnalyticsUseCase) {

        this.createTransactionUseCase = createTransactionUseCase;
        this.findTransactionUseCase = findTransactionUseCase;
        this.expenseAnalyticsUseCase = expenseAnalyticsUseCase;
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar transação por ID",
            description = """
                    Consulta os detalhes de uma transação pertencente ao usuário autenticado.
                    Retorna os dados da movimentação, seu status e as informações de cotação
                    de USD e EUR, quando disponíveis.
                    """,
            tags = {"Transações"}
    )
    public ResponseEntity<TransactionResponse> findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        log.debug(
                "Recebida solicitação para consultar transação {} do usuário {}.",
                id,
                authenticatedUser.id()
        );

        Transaction transaction = findTransactionUseCase.findById(id)
                .filter(item -> item.getOwnerId().equals(authenticatedUser.id()))
                .orElseThrow(() -> new TransactionNotFoundException(
                        "Transação não encontrada."
                ));

        log.info(
                "Consulta da transação {} concluída para o usuário {}. Status: {}.",
                transaction.getId(),
                authenticatedUser.id(),
                transaction.getStatus()
        );

        return ResponseEntity.ok(toResponse(transaction));
    }

    @GetMapping
    @Operation(
            summary = "Listar transações",
            description = """
                    Lista o histórico de transações do usuário autenticado.
                    Permite aplicar filtros opcionais por data inicial, data final
                    e tipo de transação.
                    """,
            tags = {"Transações"}
    )
    public List<TransactionResponse> findAllByOwnerId(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,
            @RequestParam(required = false) TransactionType type) {

        log.debug(
                "Recebida solicitação para listar transações do usuário {}. "
                        + "Período: {} até {}. Tipo: {}.",
                authenticatedUser.id(),
                startDate,
                endDate,
                type
        );

        List<TransactionResponse> transactions =
                findTransactionUseCase.findAllByOwnerId(
                                authenticatedUser.id(), startDate, endDate, type)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        log.info(
                "Listagem de transações concluída para o usuário {}. "
                        + "Quantidade encontrada: {}.",
                authenticatedUser.id(),
                transactions.size()
        );

        return transactions;
    }

    @GetMapping(value = "/report", produces = "text/csv")
    @Operation(
            summary = "Exportar relatório de transações em CSV",
            description = """
                    Exporta as transações do usuário autenticado em formato CSV,
                    incluindo movimentações aprovadas e rejeitadas dentro do período informado.
                    """,
            tags = {"Relatórios"}
    )
    public ResponseEntity<byte[]> exportReport(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.debug(
                "Recebida solicitação de exportação CSV para o usuário {}. "
                        + "Período: {} até {}.",
                authenticatedUser.id(),
                startDate,
                endDate
        );

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final."
            );
        }

        List<Transaction> transactions =
                findTransactionUseCase.findAllByOwnerId(
                        authenticatedUser.id(),
                        startDate.atStartOfDay(),
                        endDate.atTime(23, 59, 59, 999_999_999),
                        null
                );

        byte[] csv = TransactionCsvReportGenerator.generate(transactions);

        log.info(
                "Relatório CSV gerado para o usuário {}. "
                        + "Quantidade de transações: {}.",
                authenticatedUser.id(),
                transactions.size()
        );

        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"relatorio-transacoes.csv\""
                )
                .body(csv);
    }

    @PostMapping("/deposits")
    @Operation(
            summary = "Registrar depósito",
            description = """
                    Registra um depósito na conta do usuário autenticado.
                    O depósito não exige validação de saldo disponível na API de contas.
                    """,
            tags = {"Registro de transações"}
    )
    public ResponseEntity<TransactionResponse> createDeposit(
            @Valid @RequestBody CreateTransactionRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        log.info(
                "Recebida solicitação HTTP para registrar depósito do usuário {}.",
                authenticatedUser.id()
        );

        Transaction transaction = createTransactionUseCase.createDeposit(
                authenticatedUser.id(),
                request.amount(),
                request.description()
        );

        log.info(
                "Solicitação HTTP de depósito concluída. Transação: {}. "
                        + "Usuário: {}. Status: {}.",
                transaction.getId(),
                authenticatedUser.id(),
                transaction.getStatus()
        );

        return createdResponse(transaction);
    }

    @PostMapping("/withdrawal")
    @Operation(
            summary = "Registrar saque",
            description = """
                    Registra um saque na conta do usuário autenticado.
                    A operação está sujeita à validação de saldo e limites da conta.
                    """,
            tags = {"Registro de transações"}
    )
    public ResponseEntity<TransactionResponse> createWithdrawal(
            @Valid @RequestBody CreateTransactionRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        log.info(
                "Recebida solicitação HTTP para registrar saque do usuário {}.",
                authenticatedUser.id()
        );

        Transaction transaction = createTransactionUseCase.createWithdrawal(
                authenticatedUser.id(),
                request.amount(),
                request.description()
        );

        log.info(
                "Solicitação HTTP de saque concluída. Transação: {}. "
                        + "Usuário: {}. Status: {}.",
                transaction.getId(),
                authenticatedUser.id(),
                transaction.getStatus()
        );

        return createdResponse(transaction);
    }

    @PostMapping("/transfers")
    @Operation(
            summary = "Registrar transferência",
            description = """
                    Registra uma transferência do usuário autenticado para outro usuário.
                    A operação está sujeita às validações de saldo e limites da conta.
                    """,
            tags = {"Registro de transações"}
    )
    public ResponseEntity<TransactionResponse> createTransfer(
            @Valid @RequestBody CreateTransferRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        log.info(
                "Recebida solicitação HTTP de transferência. "
                        + "Usuário de origem: {}. Usuário de destino: {}.",
                authenticatedUser.id(),
                request.destinationUserId()
        );

        Transaction transaction = createTransactionUseCase.createTransfer(
                authenticatedUser.id(),
                request.destinationUserId(),
                request.amount(),
                request.description()
        );

        log.info(
                "Solicitação HTTP de transferência concluída. "
                        + "Transação: {}. Origem: {}. Destino: {}. Status: {}.",
                transaction.getId(),
                authenticatedUser.id(),
                request.destinationUserId(),
                transaction.getStatus()
        );

        return createdResponse(transaction);
    }

    @PostMapping("/purchase")
    @Operation(
            summary = "Registrar compra",
            description = """
                    Registra uma compra para o usuário autenticado,
                    informando o valor, a descrição e a categoria da despesa.
                    A operação está sujeita às validações de saldo e limites da conta.
                    """,
            tags = {"Registro de transações"}
    )
    public ResponseEntity<TransactionResponse> createPurchase(
            @Valid @RequestBody CreatePurchaseRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        log.info(
                "Recebida solicitação HTTP para registrar compra do usuário {}.",
                authenticatedUser.id()
        );

        Transaction transaction = createTransactionUseCase.createPurchase(
                authenticatedUser.id(),
                request.amount(),
                request.description(),
                request.category()
        );

        log.info(
                "Solicitação HTTP de compra concluída. Transação: {}. "
                        + "Usuário: {}. Status: {}.",
                transaction.getId(),
                authenticatedUser.id(),
                transaction.getStatus()
        );

        return createdResponse(transaction);
    }

    @GetMapping("/analytics/category")
    @Operation(
            summary = "Analisar despesas por categoria",
            description = """
                    Retorna as despesas aprovadas agrupadas por categoria,
                    incluindo o total geral do período.
                    """,
            tags = {"Análise de despesas"}
    )
    public ExpenseAnalytics.CategorySummary analyzeByCategory(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.debug(
                "Recebida solicitação de análise por categoria para o usuário {}. "
                        + "Período: {} até {}.",
                authenticatedUser.id(),
                startDate,
                endDate
        );

        ExpenseAnalytics.CategorySummary summary =
                expenseAnalyticsUseCase.analyze(
                        authenticatedUser.id(), startDate, endDate
                ).categorySummary();

        log.info(
                "Análise de despesas por categoria concluída para o usuário {}.",
                authenticatedUser.id()
        );

        return summary;
    }

    @GetMapping("/analytics/day")
    @Operation(
            summary = "Analisar despesas por dia",
            description = """
                    Retorna o total de despesas aprovadas agrupadas por dia,
                    considerando o período informado.
                    """,
            tags = {"Análise de despesas"}
    )
    public List<ExpenseAnalytics.DailyExpense> analyzeByDay(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.debug(
                "Recebida solicitação de análise diária para o usuário {}. "
                        + "Período: {} até {}.",
                authenticatedUser.id(),
                startDate,
                endDate
        );

        List<ExpenseAnalytics.DailyExpense> expenses =
                expenseAnalyticsUseCase.analyze(
                        authenticatedUser.id(), startDate, endDate
                ).dailyExpenses();

        log.info(
                "Análise diária concluída para o usuário {}. "
                        + "Quantidade de dias encontrados: {}.",
                authenticatedUser.id(),
                expenses.size()
        );

        return expenses;
    }

    @GetMapping("/analytics/month")
    @Operation(
            summary = "Analisar despesas por mês",
            description = """
                    Retorna o total de despesas aprovadas agrupadas por mês,
                    considerando o período informado.
                    """,
            tags = {"Análise de despesas"}
    )
    public List<ExpenseAnalytics.MonthlyExpense> analyzeByMonth(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.debug(
                "Recebida solicitação de análise mensal para o usuário {}. "
                        + "Período: {} até {}.",
                authenticatedUser.id(),
                startDate,
                endDate
        );

        List<ExpenseAnalytics.MonthlyExpense> expenses =
                expenseAnalyticsUseCase.analyze(
                        authenticatedUser.id(), startDate, endDate
                ).monthlyExpenses();

        log.info(
                "Análise mensal concluída para o usuário {}. "
                        + "Quantidade de meses encontrados: {}.",
                authenticatedUser.id(),
                expenses.size()
        );

        return expenses;
    }

    private ResponseEntity<TransactionResponse> createdResponse(
            Transaction transaction) {

        var location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/transactions/{id}")
                .buildAndExpand(transaction.getId())
                .toUri();

        return ResponseEntity.created(location).body(toResponse(transaction));
    }

    private TransactionResponse toResponse(Transaction transaction) {
        boolean usdQuoteAvailable =
                transaction.getUsdExchangeRate() != null
                        && transaction.getUsdQuoteDate() != null;

        boolean eurQuoteAvailable =
                transaction.getEurExchangeRate() != null
                        && transaction.getEurQuoteDate() != null;

        return new TransactionResponse(
                transaction.getId(),
                transaction.getOwnerId(),
                transaction.getDestinationUserId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCreatedAt(),
                transaction.getDescription(),
                transaction.getCategory(),
                transaction.getStatus(),
                transaction.getRejectionReason(),
                transaction.getUsdExchangeRate(),
                transaction.getUsdQuoteDate(),
                usdQuoteAvailable,
                transaction.getEurExchangeRate(),
                transaction.getEurQuoteDate(),
                eurQuoteAvailable,
                transaction.getBalanceBefore(),
                transaction.getBalanceAfter()
        );
    }
}