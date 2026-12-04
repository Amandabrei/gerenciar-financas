import axios from 'axios'
import type {
  AuthenticateUserRequest,
  CreateUserRequest,
  User,
  LoginResponse,
  UpdateUserRequest,
} from '../types/user'

const usersApi = axios.create({
  baseURL: '/api/users',
  headers: { 'Content-Type': 'application/json' },
})

export async function createUser(data: CreateUserRequest): Promise<User> {
  const response = await usersApi.post<User>('', data)
  return response.data
}

export async function authenticateUser(
    data: AuthenticateUserRequest,
): Promise<LoginResponse> {
  const response = await usersApi.post<LoginResponse>('/authenticate', data)
  return response.data
}

export async function updateUserProfile(
    accessToken: string,
    userId: string | number,
    data: UpdateUserRequest,
): Promise<User> {
  const authenticatedApi = axios.create({
    baseURL: '/api/users',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${accessToken}`,
    },
  })

  const response = await authenticatedApi.put<User>(`/${userId}`, data)
  return response.data
}