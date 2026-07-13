import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import EditIcon from '@mui/icons-material/Edit';
import ImageIcon from '@mui/icons-material/Image';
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

const emptyProduct = {
  sku: '',
  name: '',
  description: '',
  price: '',
  stockQuantity: 0,
  active: true,
};

export default function ProductsPage() {
  const [rows, setRows] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [query, setQuery] = useState('');
  const [active, setActive] = useState('true');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyProduct);

  const loadProducts = useCallback(async (nextPage, nextSize) => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.get('/products', {
        params: {
          page: nextPage,
          size: nextSize,
          sort: 'name,asc',
          query: query || undefined,
          active: active === '' ? undefined : active,
        },
      });
      setRows(data.content || []);
      setTotal(data.totalElements || 0);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [active, query]);

  useEffect(() => {
    loadProducts(0, size);
    setPage(0);
  }, [loadProducts, size]);

  function openCreate() {
    setEditing(null);
    setForm(emptyProduct);
    setDialogOpen(true);
  }

  function openEdit(product) {
    setEditing(product);
    setForm({
      ...product,
      price: product.price || '',
      stockQuantity: product.stockQuantity ?? 0,
    });
    setDialogOpen(true);
  }

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function saveProduct(event) {
    event.preventDefault();
    const payload = {
      ...form,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      active: form.active === true || form.active === 'true',
    };
    try {
      if (editing) {
        await api.put(`/products/${editing.id}`, payload);
      } else {
        await api.post('/products', payload);
      }
      setDialogOpen(false);
      loadProducts(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function deactivateProduct(product) {
    if (!window.confirm(`Deactivate ${product.name}?`)) {
      return;
    }
    try {
      await api.delete(`/products/${product.id}`);
      loadProducts(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function uploadImage(product, file) {
    if (!file) {
      return;
    }
    const body = new FormData();
    body.append('file', file);
    try {
      await api.post(`/products/${product.id}/image`, body, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      loadProducts(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  return (
    <Box className="page-grid">
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="space-between" alignItems={{ sm: 'center' }}>
        <Box>
          <Typography variant="h4">Products</Typography>
          <Typography color="text.secondary">Catalog, stock, images, and product status.</Typography>
        </Box>
        <Stack direction="row" spacing={1}>
          <Tooltip title="Refresh products">
            <IconButton onClick={() => loadProducts(page, size)} disabled={loading}>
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
            <TextField select label="Status" value={active} onChange={(event) => setActive(event.target.value)} sx={{ minWidth: 180 }}>
              <MenuItem value="true">Active</MenuItem>
              <MenuItem value="false">Inactive</MenuItem>
              <MenuItem value="">All</MenuItem>
            </TextField>
          </Stack>

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Product</TableCell>
                  <TableCell>SKU</TableCell>
                  <TableCell align="right">Price</TableCell>
                  <TableCell align="right">Stock</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {rows.map((product) => (
                  <TableRow key={product.id} hover>
                    <TableCell>
                      <Stack direction="row" spacing={1.25} alignItems="center">
                        <Avatar src={product.imageUrl ? `http://localhost:8080${product.imageUrl}` : undefined} variant="rounded">
                          <ImageIcon />
                        </Avatar>
                        <Box sx={{ minWidth: 0 }}>
                          <Typography fontWeight={700}>{product.name}</Typography>
                          <Typography variant="caption" color="text.secondary" noWrap>
                            {product.description || 'No description'}
                          </Typography>
                        </Box>
                      </Stack>
                    </TableCell>
                    <TableCell>{product.sku}</TableCell>
                    <TableCell align="right">{formatCurrency(product.price)}</TableCell>
                    <TableCell align="right">{product.stockQuantity}</TableCell>
                    <TableCell>
                      <Chip size="small" color={product.active ? 'success' : 'default'} label={product.active ? 'ACTIVE' : 'INACTIVE'} />
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="Upload image">
                        <IconButton component="label">
                          <UploadIcon />
                          <input hidden accept="image/*" type="file" onChange={(event) => uploadImage(product, event.target.files?.[0])} />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Edit product">
                        <IconButton onClick={() => openEdit(product)}>
                          <EditIcon />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Deactivate product">
                        <IconButton color="error" onClick={() => deactivateProduct(product)}>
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
              loadProducts(nextPage, size);
            }}
            onRowsPerPageChange={(event) => {
              const nextSize = Number(event.target.value);
              setSize(nextSize);
              setPage(0);
              loadProducts(0, nextSize);
            }}
          />
        </CardContent>
      </Card>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} fullWidth maxWidth="md">
        <Box component="form" onSubmit={saveProduct}>
          <DialogTitle>{editing ? 'Edit Product' : 'Add Product'}</DialogTitle>
          <DialogContent>
            <Box className="form-grid" sx={{ pt: 1 }}>
              <TextField label="SKU" value={form.sku} onChange={(event) => update('sku', event.target.value)} required />
              <TextField label="Name" value={form.name} onChange={(event) => update('name', event.target.value)} required />
              <TextField label="Price" type="number" value={form.price} onChange={(event) => update('price', event.target.value)} required />
              <TextField label="Stock" type="number" value={form.stockQuantity} onChange={(event) => update('stockQuantity', event.target.value)} required />
              <TextField select label="Status" value={String(form.active)} onChange={(event) => update('active', event.target.value)}>
                <MenuItem value="true">Active</MenuItem>
                <MenuItem value="false">Inactive</MenuItem>
              </TextField>
              <TextField className="full-width" label="Description" value={form.description || ''} onChange={(event) => update('description', event.target.value)} multiline minRows={3} />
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

function formatCurrency(value) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0));
}
