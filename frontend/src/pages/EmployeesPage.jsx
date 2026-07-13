import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import EditIcon from '@mui/icons-material/Edit';
import RefreshIcon from '@mui/icons-material/Refresh';
import SearchIcon from '@mui/icons-material/Search';
import UploadIcon from '@mui/icons-material/Upload';
import {
  Alert,
  Avatar,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  InputAdornment,
  MenuItem,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material';
import { useCallback, useEffect, useState } from 'react';
import { api, apiError } from '../api/client.js';

const emptyEmployee = {
  employeeCode: '',
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  department: '',
  jobTitle: '',
  managerName: '',
  location: '',
  employmentType: 'FULL_TIME',
  status: 'ACTIVE',
  dateOfJoining: '',
  salary: '',
  summary: '',
  skillsText: '',
};

export default function EmployeesPage() {
  const [rows, setRows] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyEmployee);

  const loadEmployees = useCallback(async (nextPage, nextSize) => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.get('/employees', {
        params: {
          page: nextPage,
          size: nextSize,
          sort: 'firstName,asc',
          query: query || undefined,
          status: status || undefined,
        },
      });
      setRows(data.content || []);
      setTotal(data.totalElements || 0);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [query, status]);

  useEffect(() => {
    loadEmployees(0, size);
    setPage(0);
  }, [loadEmployees, size]);

  function openCreate() {
    setEditing(null);
    setForm(emptyEmployee);
    setDialogOpen(true);
  }

  function openEdit(employee) {
    setEditing(employee);
    setForm({
      ...employee,
      dateOfJoining: employee.dateOfJoining || '',
      salary: employee.salary || '',
      skillsText: (employee.skills || []).join(', '),
    });
    setDialogOpen(true);
  }

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function saveEmployee(event) {
    event.preventDefault();
    const payload = {
      ...form,
      salary: form.salary === '' ? null : Number(form.salary),
      skills: form.skillsText
        .split(',')
        .map((skill) => skill.trim())
        .filter(Boolean),
    };
    delete payload.skillsText;
    try {
      if (editing) {
        await api.put(`/employees/${editing.id}`, payload);
      } else {
        await api.post('/employees', payload);
      }
      setDialogOpen(false);
      loadEmployees(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function deleteEmployee(employee) {
    if (!window.confirm(`Delete ${employee.fullName}?`)) {
      return;
    }
    try {
      await api.delete(`/employees/${employee.id}`);
      loadEmployees(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function uploadPhoto(employee, file) {
    if (!file) {
      return;
    }
    const body = new FormData();
    body.append('file', file);
    try {
      await api.post(`/employees/${employee.id}/photo`, body, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      loadEmployees(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  return (
    <Box className="page-grid">
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="space-between" alignItems={{ sm: 'center' }}>
        <Box>
          <Typography variant="h4">Employees</Typography>
          <Typography color="text.secondary">Manage profiles, skills, departments, and employment status.</Typography>
        </Box>
        <Stack direction="row" spacing={1}>
          <Tooltip title="Refresh employees">
            <IconButton onClick={() => loadEmployees(page, size)} disabled={loading}>
              <RefreshIcon />
            </IconButton>
          </Tooltip>
          <Button startIcon={<AddIcon />} variant="contained" onClick={openCreate}>
            Add
          </Button>
        </Stack>
      </Stack>

      {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}

      <Card sx={{ borderRadius: 1 }}>
        <CardContent>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mb: 2 }}>
            <TextField
              label="Search"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              fullWidth
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start">
                    <SearchIcon />
                  </InputAdornment>
                ),
              }}
            />
            <TextField select label="Status" value={status} onChange={(event) => setStatus(event.target.value)} sx={{ minWidth: 180 }}>
              <MenuItem value="">All</MenuItem>
              <MenuItem value="ACTIVE">Active</MenuItem>
              <MenuItem value="ON_LEAVE">On Leave</MenuItem>
              <MenuItem value="INACTIVE">Inactive</MenuItem>
            </TextField>
          </Stack>

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Employee</TableCell>
                  <TableCell className="hide-mobile">Department</TableCell>
                  <TableCell>Role</TableCell>
                  <TableCell className="hide-mobile">Skills</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {rows.map((employee) => (
                  <TableRow key={employee.id} hover>
                    <TableCell>
                      <Stack direction="row" spacing={1.25} alignItems="center">
                        <Avatar src={employee.profilePictureUrl ? `http://localhost:8080${employee.profilePictureUrl}` : undefined}>
                          {employee.firstName?.[0]}
                        </Avatar>
                        <Box sx={{ minWidth: 0 }}>
                          <Typography fontWeight={700}>{employee.fullName}</Typography>
                          <Typography variant="caption" color="text.secondary" noWrap>
                            {employee.employeeCode} • {employee.email}
                          </Typography>
                        </Box>
                      </Stack>
                    </TableCell>
                    <TableCell className="hide-mobile">{employee.department}</TableCell>
                    <TableCell>{employee.jobTitle}</TableCell>
                    <TableCell className="hide-mobile">
                      <Stack direction="row" gap={0.5} flexWrap="wrap">
                        {(employee.skills || []).slice(0, 3).map((skill) => (
                          <Chip size="small" key={skill} label={skill} />
                        ))}
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <Chip
                        size="small"
                        color={employee.status === 'ACTIVE' ? 'success' : employee.status === 'ON_LEAVE' ? 'warning' : 'default'}
                        label={employee.status}
                      />
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="Upload photo">
                        <IconButton component="label">
                          <UploadIcon />
                          <input hidden accept="image/*" type="file" onChange={(event) => uploadPhoto(employee, event.target.files?.[0])} />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Edit employee">
                        <IconButton onClick={() => openEdit(employee)}>
                          <EditIcon />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Delete employee">
                        <IconButton color="error" onClick={() => deleteEmployee(employee)}>
                          <DeleteIcon />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
          <TablePagination
            component="div"
            count={total}
            page={page}
            rowsPerPage={size}
            rowsPerPageOptions={[5, 10, 20]}
            onPageChange={(_, nextPage) => {
              setPage(nextPage);
              loadEmployees(nextPage, size);
            }}
            onRowsPerPageChange={(event) => {
              const nextSize = Number(event.target.value);
              setSize(nextSize);
              setPage(0);
              loadEmployees(0, nextSize);
            }}
          />
        </CardContent>
      </Card>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} fullWidth maxWidth="md">
        <Box component="form" onSubmit={saveEmployee}>
          <DialogTitle>{editing ? 'Edit Employee' : 'Add Employee'}</DialogTitle>
          <DialogContent>
            <Box className="form-grid" sx={{ pt: 1 }}>
              <TextField label="Employee Code" value={form.employeeCode} onChange={(event) => update('employeeCode', event.target.value)} required />
              <TextField label="Email" type="email" value={form.email} onChange={(event) => update('email', event.target.value)} required />
              <TextField label="First Name" value={form.firstName} onChange={(event) => update('firstName', event.target.value)} required />
              <TextField label="Last Name" value={form.lastName} onChange={(event) => update('lastName', event.target.value)} required />
              <TextField label="Phone" value={form.phone || ''} onChange={(event) => update('phone', event.target.value)} />
              <TextField label="Department" value={form.department || ''} onChange={(event) => update('department', event.target.value)} />
              <TextField label="Job Title" value={form.jobTitle || ''} onChange={(event) => update('jobTitle', event.target.value)} />
              <TextField label="Manager" value={form.managerName || ''} onChange={(event) => update('managerName', event.target.value)} />
              <TextField label="Location" value={form.location || ''} onChange={(event) => update('location', event.target.value)} />
              <TextField select label="Employment Type" value={form.employmentType} onChange={(event) => update('employmentType', event.target.value)}>
                <MenuItem value="FULL_TIME">Full Time</MenuItem>
                <MenuItem value="PART_TIME">Part Time</MenuItem>
                <MenuItem value="CONTRACT">Contract</MenuItem>
                <MenuItem value="INTERN">Intern</MenuItem>
              </TextField>
              <TextField select label="Status" value={form.status} onChange={(event) => update('status', event.target.value)}>
                <MenuItem value="ACTIVE">Active</MenuItem>
                <MenuItem value="ON_LEAVE">On Leave</MenuItem>
                <MenuItem value="INACTIVE">Inactive</MenuItem>
              </TextField>
              <TextField label="Joining Date" type="date" value={form.dateOfJoining || ''} onChange={(event) => update('dateOfJoining', event.target.value)} InputLabelProps={{ shrink: true }} />
              <TextField label="Salary" type="number" value={form.salary || ''} onChange={(event) => update('salary', event.target.value)} />
              <TextField className="full-width" label="Skills" value={form.skillsText || ''} onChange={(event) => update('skillsText', event.target.value)} />
              <TextField className="full-width" label="Summary" value={form.summary || ''} onChange={(event) => update('summary', event.target.value)} multiline minRows={3} />
            </Box>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained">Save</Button>
          </DialogActions>
        </Box>
      </Dialog>
    </Box>
  );
}
