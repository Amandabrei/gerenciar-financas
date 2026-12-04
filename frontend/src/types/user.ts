export interface User {
  id: number | string
  name: string
  email: string
}

export interface CreateUserRequest {
  name: string
  email: string
  password: string
}

export interface AuthenticateUserRequest {
  email: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  id: string
  name: string
  email: string
}

export interface UpdateUserRequest {
  name: string
  email: string
  password?: string
}