import axios from 'axios'
import type {
  AccountBalanceResponse,
  DailyExpense,
  TransactionResponse,
  TransactionType,
} from '../types/transaction'

interface TransactionFilters {
  startDate?: string
  endDate?: string
  type?: TransactionType
}

function createApi(accessToken: string) {
  return axios.create({
    baseURL: '/api',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${accessToken}`,
    },
  })
}

export async function getAccountBalance(
  userId: string | number,
  accessToken: string,
): Promise<AccountBalanceResponse> {
  const api = createApi(accessToken)
  const response = await api.get<AccountBalanceResponse>(
    `/accounts/${userId}/balance`,
  )
  return response.data
}

export async function getTransactions(
  accessToken: string,
  filters: TransactionFilters = {},
): Promise<TransactionResponse[]> {
  const api = createApi(accessToken)
  const response = await api.get<TransactionResponse[]>('/transactions', {
    params: filters,
  })
  return response.data
}

export async function getDailyExpenses(
  accessToken: string,
  startDate: string,
  endDate: string,
): Promise<DailyExpense[]> {
  const api = createApi(accessToken)
  const response = await api.get<DailyExpense[]>(
    '/transactions/analytics/day',
    {
      params: { startDate, endDate },
    },
  )
  return response.data
}

interface CreateTransactionRequest {
  amount: number
  description: string
}

interface CreatePurchaseRequest extends CreateTransactionRequest {
  category: string
}

interface CreateTransferRequest extends CreateTransactionRequest {
  destinationUserId: string
}

export async function createDeposit(
  accessToken: string,
  request: CreateTransactionRequest,
): Promise<TransactionResponse> {
  const api = createApi(accessToken)
  const response = await api.post<TransactionResponse>(
    '/transactions/deposits',
    request,
  )
  return response.data
}

export async function createWithdrawal(
  accessToken: string,
  request: CreateTransactionRequest,
): Promise<TransactionResponse> {
  const api = createApi(accessToken)
  const response = await api.post<TransactionResponse>(
    '/transactions/withdrawal',
    request,
  )
  return response.data
}

export async function createPurchase(
  accessToken: string,
  request: CreatePurchaseRequest,
): Promise<TransactionResponse> {
  const api = createApi(accessToken)
  const response = await api.post<TransactionResponse>(
    '/transactions/purchase',
    request,
  )
  return response.data
}

export async function createTransfer(
  accessToken: string,
  request: CreateTransferRequest,
): Promise<TransactionResponse> {
  const api = createApi(accessToken)
  const response = await api.post<TransactionResponse>(
    '/transactions/transfers',
    request,
  )
  return response.data
}

export async function downloadTransactionReport(
  accessToken: string,
  startDate: string,
  endDate: string,
): Promise<void> {
  const api = createApi(accessToken)
  const response = await api.get('/transactions/report', {
    params: { startDate, endDate },
    responseType: 'blob',
  })

  const file = new Blob([response.data], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(file)
  const link = document.createElement('a')

  link.href = url
  link.download = 'relatorio-transacoes.csv'
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}
