import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  Stack,
  Typography,
} from '@mui/material'
import { DownloadRounded, SearchRounded } from '@mui/icons-material'
import Sidebar from '../components/Sidebar'
import Topbar from '../components/Topbar'
import { useAuth } from '../hooks/useAuth'
import {
  downloadTransactionReport,
  getTransactions,
} from '../services/transactionsService'
import type {
  TransactionResponse,
  TransactionType,
} from '../types/transaction'
import '../App.css'

function localDate(date: Date): string {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const transactionLabels: Record<TransactionType, string> = {
  DEPOSIT: 'Depósito',
  WITHDRAWAL: 'Saque',
  PURCHASE: 'Compra',
  TRANSFER: 'Transferência',
}

const currency = (value: number) =>
  value.toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  })

const dateTime = (value: string) =>
  new Date(value).toLocaleString('pt-BR')

function ReportsPage() {
  const { accessToken } = useAuth()
  const today = new Date()
  const firstDay = new Date(today.getFullYear(), today.getMonth(), 1)

  const [startDate, setStartDate] = useState(localDate(firstDay))
  const [endDate, setEndDate] = useState(localDate(today))
  const [type, setType] = useState('ALL')
  const [transactions, setTransactions] = useState<TransactionResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [downloading, setDownloading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadReport = useCallback(async () => {
    if (!accessToken) {
      setError('Sessão não encontrada. Entre novamente.')
      return
    }

    if (!startDate || !endDate || startDate > endDate) {
      setError('Informe um período válido. A data inicial deve ser anterior à final.')
      return
    }

    setLoading(true)
    setError('')
    setSuccess('')

    try {
      const result = await getTransactions(accessToken, {
        startDate: `${startDate}T00:00:00`,
        endDate: `${endDate}T23:59:59.999999999`,
        ...(type !== 'ALL' ? { type: type as TransactionType } : {}),
      })
      setTransactions(result)
    } catch {
      setError('Não foi possível carregar o relatório. Verifique se a API está disponível.')
    } finally {
      setLoading(false)
    }
  }, [accessToken, startDate, endDate, type])

  useEffect(() => {
    const timeoutId = window.setTimeout(() => {
      void loadReport()
    }, 0)

    return () => window.clearTimeout(timeoutId)
  }, [loadReport])

  const totals = useMemo(() => {
    const approved = transactions.filter(
      (transaction) => transaction.status === 'APPROVED',
    )

    return {
      income: approved
        .filter((transaction) => transaction.type === 'DEPOSIT')
        .reduce((total, transaction) => total + transaction.amount, 0),
      expenses: approved
        .filter((transaction) => transaction.type !== 'DEPOSIT')
        .reduce((total, transaction) => total + transaction.amount, 0),
      approved: approved.length,
      rejected: transactions.filter(
        (transaction) => transaction.status === 'REJECTED',
      ).length,
    }
  }, [transactions])

  async function handleDownload() {
    if (!accessToken || !startDate || !endDate || startDate > endDate) {
      setError('Selecione um período válido antes de exportar.')
      return
    }

    setDownloading(true)
    setError('')
    setSuccess('')

    try {
      await downloadTransactionReport(accessToken, startDate, endDate)
      setSuccess('Relatório CSV baixado com sucesso.')
    } catch {
      setError('Não foi possível exportar o relatório.')
    } finally {
      setDownloading(false)
    }
  }

  return (
    <Box className="app-container">
      <Sidebar />

      <main className="main-content">
        <Topbar
          title="Relatórios"
          subtitle="Consulte e exporte suas movimentações financeiras."
        />

        <section className="report-page">
          <Card className="report-filter-card">
            <CardContent>
              <Typography variant="h6" sx={{ fontWeight: 700, mb: 2 }}>
                Filtros do relatório
              </Typography>

              <div className="report-filters">
                <label className="report-date-field">
                  <span>Data inicial</span>
                  <input
                    type="date"
                    value={startDate}
                    max={endDate || undefined}
                    onChange={(event) => setStartDate(event.target.value)}
                  />
                </label>

                <label className="report-date-field">
                  <span>Data final</span>
                  <input
                    type="date"
                    value={endDate}
                    min={startDate || undefined}
                    onChange={(event) => setEndDate(event.target.value)}
                  />
                </label>

                <FormControl fullWidth size="small">
                  <InputLabel id="report-type-label">Tipo</InputLabel>
                  <Select
                    labelId="report-type-label"
                    value={type}
                    label="Tipo"
                    onChange={(event) => setType(event.target.value)}
                  >
                    <MenuItem value="ALL">Todos</MenuItem>
                    <MenuItem value="DEPOSIT">Depósitos</MenuItem>
                    <MenuItem value="WITHDRAWAL">Saques</MenuItem>
                    <MenuItem value="PURCHASE">Compras</MenuItem>
                    <MenuItem value="TRANSFER">Transferências</MenuItem>
                  </Select>
                </FormControl>

                <Button
                  variant="contained"
                  startIcon={<SearchRounded />}
                  onClick={() => void loadReport()}
                  disabled={loading}
                >
                  Consultar
                </Button>
              </div>
            </CardContent>
          </Card>

          {error && <Alert severity="error" sx={{ mt: 2 }}>{error}</Alert>}
          {success && <Alert severity="success" sx={{ mt: 2 }}>{success}</Alert>}

          <div className="report-summary-grid">
            <Card className="report-summary-card">
              <CardContent>
                <Typography color="text.secondary" variant="body2">
                  Receitas aprovadas
                </Typography>
                <Typography variant="h5" className="income-value" sx={{ fontWeight: 700 }}>
                  {currency(totals.income)}
                </Typography>
              </CardContent>
            </Card>

            <Card className="report-summary-card">
              <CardContent>
                <Typography color="text.secondary" variant="body2">
                  Despesas aprovadas
                </Typography>
                <Typography variant="h5" className="expense-value" sx={{ fontWeight: 700 }}>
                  {currency(totals.expenses)}
                </Typography>
              </CardContent>
            </Card>

            <Card className="report-summary-card">
              <CardContent>
                <Typography color="text.secondary" variant="body2">
                  Aprovadas
                </Typography>
                <Typography variant="h5" sx={{ fontWeight: 700 }}>
                  {totals.approved}
                </Typography>
              </CardContent>
            </Card>

            <Card className="report-summary-card">
              <CardContent>
                <Typography color="text.secondary" variant="body2">
                  Rejeitadas
                </Typography>
                <Typography variant="h5" sx={{ fontWeight: 700 }}>
                  {totals.rejected}
                </Typography>
              </CardContent>
            </Card>
          </div>

          <Card className="report-list-card">
            <CardContent>
              <div className="section-heading">
                <div>
                  <Typography variant="h6" sx={{ fontWeight: 700 }}>
                    Movimentações
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {transactions.length} registro(s) no período
                  </Typography>
                </div>

                <Button
                  variant="outlined"
                  startIcon={<DownloadRounded />}
                  onClick={() => void handleDownload()}
                  disabled={downloading || !transactions.length}
                >
                  {downloading ? 'Exportando...' : 'Exportar CSV'}
                </Button>
              </div>

              {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', py: 5 }}>
                  <CircularProgress />
                </Box>
              ) : transactions.length === 0 ? (
                <Typography color="text.secondary" variant="body2">
                  Nenhuma movimentação encontrada para os filtros selecionados.
                </Typography>
              ) : (
                <Stack spacing={0}>
                  {[...transactions]
                    .sort(
                      (a, b) =>
                        new Date(b.createdAt).getTime() -
                        new Date(a.createdAt).getTime(),
                    )
                    .map((transaction) => (
                      <div className="report-transaction-item" key={transaction.id}>
                        <div className="report-transaction-info">
                          <strong>
                            {transaction.description?.trim() ||
                              transactionLabels[transaction.type]}
                          </strong>
                          <span>
                            {transactionLabels[transaction.type]} • {dateTime(transaction.createdAt)}
                          </span>
                          {transaction.status === 'REJECTED' && (
                            <span className="report-rejection">
                              Rejeitada{transaction.rejectionReason
                                ? `: ${transaction.rejectionReason}`
                                : ''}
                            </span>
                          )}
                        </div>

                        <div className="report-transaction-value">
                          <strong className={
                            transaction.status === 'REJECTED'
                              ? 'report-neutral-value'
                              : transaction.type === 'DEPOSIT'
                                ? 'income-value'
                                : 'expense-value'
                          }>
                            {transaction.status === 'REJECTED'
                              ? currency(transaction.amount)
                              : `${transaction.type === 'DEPOSIT' ? '+' : '-'} ${currency(transaction.amount)}`}
                          </strong>
                          <span>{transaction.status === 'APPROVED' ? 'Aprovada' : 'Rejeitada'}</span>
                        </div>
                      </div>
                    ))}
                </Stack>
              )}
            </CardContent>
          </Card>
        </section>

        <footer className="page-footer">
          <Typography variant="caption" color="text.secondary">
            Meu Financeiro • Projeto de Gestão Financeira
          </Typography>
        </footer>
      </main>
    </Box>
  )
}

export default ReportsPage
