import { useState, type FormEvent } from 'react'
import axios from 'axios'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  TextField,
  Typography,
} from '@mui/material'
import Sidebar from '../components/Sidebar'
import Topbar from '../components/Topbar'
import { useAuth } from '../hooks/useAuth'
import { updateUserProfile } from '../services/usersService'
import '../App.css'

function SettingsPage() {
  const { user, accessToken, login } = useAuth()

  const [name, setName] = useState(user?.name ?? '')
  const [email, setEmail] = useState(user?.email ?? '')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSuccess('')

    if (!user || !accessToken) {
      setError('Sua sessão não foi encontrada. Entre novamente.')
      return
    }

    const normalizedEmail = email.trim().toLowerCase()

    setLoading(true)

    try {
      const updatedUser = await updateUserProfile(accessToken, user.id, {
        name: name.trim(),
        email: normalizedEmail,
        ...(password.length > 0 ? { password } : {}),
      })

      login(updatedUser, accessToken)
      setName(updatedUser.name)
      setEmail(updatedUser.email)
      setPassword('')
      setSuccess('Dados da conta atualizados com sucesso.')
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const data = err.response?.data
        const message = typeof data === 'string' ? data : data?.message

        if (err.response?.status === 409) {
          setError('Este e-mail já está cadastrado em outra conta.')
        } else if (err.response?.status === 401) {
          setError('Não foi possível autenticar sua conta. Faça login novamente.')
        } else {
          setError(message || 'Não foi possível atualizar seus dados. Tente novamente.')
        }
      } else {
        setError('Ocorreu um erro inesperado ao atualizar sua conta.')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <Box className="app-container">
      <Sidebar />

      <main className="main-content">
        <Topbar
          title="Configurações"
          subtitle="Gerencie seus dados e suas informações de acesso."
        />

        <section className="settings-page">
          <Card className="settings-card">
            <CardContent>
              <Typography variant="h6" sx={{ fontWeight: 700, mb: 1 }}>
                Dados da conta
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                Atualize seu nome, e-mail ou senha de acesso.
              </Typography>

              {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
              {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}

              <Box component="form" onSubmit={handleSubmit}>
                <TextField
                  label="Nome completo"
                  value={name}
                  onChange={(event) => setName(event.target.value)}
                  fullWidth
                  required
                  slotProps={{ htmlInput: { maxLength: 120 } }}
                  sx={{ mb: 2 }}
                />

                <TextField
                  label="E-mail"
                  type="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  fullWidth
                  required
                  slotProps={{ htmlInput: { maxLength: 180 } }}
                  sx={{ mb: 2 }}
                />

                <Typography variant="subtitle2" sx={{ mb: 1 }}>
                  Alterar senha
                </Typography>

                <TextField
                  label="Nova senha"
                  type="password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  fullWidth
                  placeholder="Deixe em branco para manter a senha atual"
                  helperText="Se desejar alterar, informe entre 8 e 100 caracteres."
                  slotProps={{ htmlInput: { minLength: 8, maxLength: 100 } }}
                  sx={{ mb: 3 }}
                />

                <Button
                  type="submit"
                  variant="contained"
                  disabled={loading || !name.trim() || !email.trim()}
                >
                  {loading ? (
                    <>
                      <CircularProgress size={18} color="inherit" sx={{ mr: 1 }} />
                      Salvando...
                    </>
                  ) : 'Salvar alterações'}
                </Button>
              </Box>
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

export default SettingsPage
