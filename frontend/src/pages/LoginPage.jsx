import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import LockIcon from '@mui/icons-material/Lock';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import {
  Alert,
  Avatar,
  Box,
  Button,
  Card,
  CardContent,
  Stack,
  Tab,
  Tabs,
  TextField,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

export default function LoginPage() {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ name: '', email: 'admin@example.com', password: 'admin123' });
  const [error, setError] = useState('');
  const { login, register, loading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const destination = location.state?.from?.pathname || '/';

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function submit(event) {
    event.preventDefault();
    setError('');
    try {
      if (mode === 'login') {
        await login({ email: form.email, password: form.password });
      } else {
        await register(form);
      }
      navigate(destination, { replace: true });
    } catch (exception) {
      setError(exception.message);
    }
  }

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        px: 2,
        py: 4,
        bgcolor: 'background.default',
      }}
    >
      <Card sx={{ width: '100%', maxWidth: 440, borderRadius: 1 }}>
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={2.5}>
            <Stack direction="row" spacing={1.5} alignItems="center">
              <Avatar sx={{ bgcolor: 'secondary.main' }}>
                <AutoAwesomeIcon />
              </Avatar>
              <Box>
                <Typography variant="h5">Employee AI</Typography>
                <Typography variant="body2" color="text.secondary">
                  Admin: admin@example.com / admin123
                </Typography>
              </Box>
            </Stack>

            <Tabs value={mode} onChange={(_, value) => setMode(value)}>
              <Tab value="login" icon={<LockIcon />} iconPosition="start" label="Login" />
              <Tab value="register" icon={<PersonAddIcon />} iconPosition="start" label="Register" />
            </Tabs>

            {error && <Alert severity="error">{error}</Alert>}

            <Box component="form" onSubmit={submit}>
              <Stack spacing={2}>
                {mode === 'register' && (
                  <TextField
                    label="Name"
                    value={form.name}
                    onChange={(event) => update('name', event.target.value)}
                    required
                    fullWidth
                  />
                )}
                <TextField
                  label="Email"
                  type="email"
                  value={form.email}
                  onChange={(event) => update('email', event.target.value)}
                  required
                  fullWidth
                />
                <TextField
                  label="Password"
                  type="password"
                  value={form.password}
                  onChange={(event) => update('password', event.target.value)}
                  required
                  fullWidth
                />
                <Button type="submit" variant="contained" size="large" disabled={loading}>
                  {mode === 'login' ? 'Login' : 'Create Account'}
                </Button>
              </Stack>
            </Box>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}
