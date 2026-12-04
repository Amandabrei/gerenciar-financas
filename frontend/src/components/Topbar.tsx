import { useState } from 'react'
import {
  Avatar,
  IconButton,
  Menu,
  MenuItem,
  ListItemText,
  Typography,
} from '@mui/material'
import { NotificationsNoneRounded } from '@mui/icons-material'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

interface TopbarProps {
  title?: string
  subtitle?: string
}

function Topbar({
  title = 'Visão geral',
  subtitle = 'Acompanhe sua vida financeira.',
}: TopbarProps) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null)

  const initials = user?.name
    ?.trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase() || 'U'

  function handleLogout() {
    setAnchorEl(null)
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="topbar">
      <div>
        <Typography variant="h5" sx={{ fontWeight: 700 }}>
          {title}
        </Typography>
        <Typography variant="body2" color="text.secondary">
          {subtitle}
        </Typography>
      </div>

      <div className="topbar-actions">
        <IconButton aria-label="Notificações">
          <NotificationsNoneRounded />
        </IconButton>

        <IconButton
          aria-label="Abrir menu da conta"
          onClick={(event) => setAnchorEl(event.currentTarget)}
          aria-controls={anchorEl ? 'account-menu' : undefined}
          aria-haspopup="true"
          aria-expanded={Boolean(anchorEl)}
        >
          <Avatar className="topbar-avatar">{initials}</Avatar>
        </IconButton>

        <Menu
          id="account-menu"
          anchorEl={anchorEl}
          open={Boolean(anchorEl)}
          onClose={() => setAnchorEl(null)}
          anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
          transformOrigin={{ vertical: 'top', horizontal: 'right' }}
        >
          <MenuItem disabled>
            <ListItemText
              primary={user?.name ?? 'Usuário'}
              secondary={user?.email ?? ''}
            />
          </MenuItem>
          <MenuItem onClick={() => {
            setAnchorEl(null)
            navigate('/configuracoes')
          }}>
            Configurações da conta
          </MenuItem>
          <MenuItem onClick={handleLogout}>
            Sair da conta
          </MenuItem>
        </Menu>
      </div>
    </header>
  )
}

export default Topbar
