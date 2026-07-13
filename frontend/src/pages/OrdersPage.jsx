import CancelIcon from '@mui/icons-material/Cancel';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import PaymentsIcon from '@mui/icons-material/Payments';
import PendingActionsIcon from '@mui/icons-material/PendingActions';
import RefreshIcon from '@mui/icons-material/Refresh';
import ShoppingCartIcon from '@mui/icons-material/ShoppingCart';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  IconButton,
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
import { useCallback, useEffect, useMemo, useState } from 'react';
import { api, apiError } from '../api/client.js';
import MetricTile from '../components/MetricTile.jsx';

const emptyOrder = {
  customerName: 'Acme HR',
  customerEmail: 'buyer@example.com',
  productId: '',
  quantity: 1,
};

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [metrics, setMetrics] = useState(null);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [status, setStatus] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState(emptyOrder);

  const loadOrders = useCallback(async (nextPage, nextSize) => {
    setLoading(true);
    setError('');
    try {
      const [{ data: ordersData }, { data: metricsData }, { data: catalogData }] = await Promise.all([
        api.get('/orders', {
          params: {
            page: nextPage,
            size: nextSize,
            sort: 'createdAt,desc',
            status: status || undefined,
          },
        }),
        api.get('/orders/metrics'),
        api.get('/products/catalog'),
      ]);
      setOrders(ordersData.content || []);
      setTotal(ordersData.totalElements || 0);
      setMetrics(metricsData);
      setProducts(catalogData || []);
      setForm((current) => ({ ...current, productId: current.productId || catalogData?.[0]?.id || '' }));
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [status]);

  useEffect(() => {
    loadOrders(0, size);
    setPage(0);
  }, [loadOrders, size]);

  const selectedProduct = useMemo(
    () => products.find((product) => product.id === Number(form.productId)),
    [products, form.productId],
  );

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function createOrder(event) {
    event.preventDefault();
    try {
      await api.post('/orders', {
        customerName: form.customerName,
        customerEmail: form.customerEmail,
        items: [{ productId: Number(form.productId), quantity: Number(form.quantity) }],
      });
      setForm((current) => ({ ...current, quantity: 1 }));
      loadOrders(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function simulatePayment(order, paymentMethod) {
    try {
      await api.post(`/orders/${order.id}/payments/simulate`, { paymentMethod });
      loadOrders(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function transitionOrder(order, action) {
    try {
      await api.post(`/orders/${order.id}/${action}`);
      loadOrders(page, size);
    } catch (err) {
      setError(apiError(err));
    }
  }

  return (
    <Box className="page-grid">
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="space-between" alignItems={{ sm: 'center' }}>
        <Box>
          <Typography variant="h4">Orders</Typography>
          <Typography color="text.secondary">Create orders, simulate payments, and track fulfillment.</Typography>
        </Box>
        <Tooltip title="Refresh orders">
          <IconButton onClick={() => loadOrders(page, size)} disabled={loading}>
            <RefreshIcon />
          </IconButton>
        </Tooltip>
      </Stack>

      {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}

      {metrics && (
        <Box className="metric-grid">
          <MetricTile label="Total Orders" value={metrics.totalOrders} helper="All customer orders" color="#175cd3" icon={<ShoppingCartIcon />} />
          <MetricTile label="Paid Orders" value={metrics.paidOrders} helper={formatCurrency(metrics.paidRevenue)} color="#14804a" icon={<PaymentsIcon />} />
          <MetricTile label="Pending" value={metrics.pendingPayments} helper="Waiting for payment" color="#b54708" icon={<PendingActionsIcon />} />
          <MetricTile label="Failed" value={metrics.failedPayments} helper="Payment simulation failures" color="#c2410c" icon={<ErrorOutlineIcon />} />
        </Box>
      )}

      <Card sx={{ borderRadius: 1 }}>
        <CardContent>
          <Box component="form" onSubmit={createOrder} className="form-grid">
            <TextField label="Customer" value={form.customerName} onChange={(event) => update('customerName', event.target.value)} required />
            <TextField label="Email" type="email" value={form.customerEmail} onChange={(event) => update('customerEmail', event.target.value)} required />
            <TextField select label="Product" value={form.productId} onChange={(event) => update('productId', event.target.value)} required>
              {products.map((product) => (
                <MenuItem key={product.id} value={product.id}>
                  {product.name} - {formatCurrency(product.price)} - stock {product.stockQuantity}
                </MenuItem>
              ))}
            </TextField>
            <TextField label="Quantity" type="number" value={form.quantity} onChange={(event) => update('quantity', event.target.value)} required inputProps={{ min: 1 }} />
            <Stack direction="row" spacing={1} alignItems="center" className="full-width">
              <Button type="submit" variant="contained" startIcon={<ShoppingCartIcon />} disabled={!selectedProduct}>
                Create Order
              </Button>
              {selectedProduct && (
                <Typography color="text.secondary">
                  Line total: {formatCurrency(Number(selectedProduct.price) * Number(form.quantity || 0))}
                </Typography>
              )}
            </Stack>
          </Box>
        </CardContent>
      </Card>

      <Card sx={{ borderRadius: 1 }}>
        <CardContent>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mb: 2 }}>
            <TextField select label="Order Status" value={status} onChange={(event) => setStatus(event.target.value)} sx={{ minWidth: 220 }}>
              <MenuItem value="">All</MenuItem>
              <MenuItem value="CREATED">Created</MenuItem>
              <MenuItem value="PAID">Paid</MenuItem>
              <MenuItem value="PAYMENT_FAILED">Payment Failed</MenuItem>
              <MenuItem value="CANCELLED">Cancelled</MenuItem>
              <MenuItem value="FULFILLED">Fulfilled</MenuItem>
            </TextField>
          </Stack>
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Order</TableCell>
                  <TableCell>Customer</TableCell>
                  <TableCell>Items</TableCell>
                  <TableCell align="right">Total</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {orders.map((order) => (
                  <TableRow key={order.id} hover>
                    <TableCell>
                      <Typography fontWeight={700}>{order.orderNumber}</Typography>
                      <Typography variant="caption" color="text.secondary">
                        {order.paymentReference || 'No payment reference'}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography>{order.customerName}</Typography>
                      <Typography variant="caption" color="text.secondary">{order.customerEmail}</Typography>
                    </TableCell>
                    <TableCell>
                      {(order.items || []).map((item) => (
                        <Typography key={item.id} variant="body2">
                          {item.productName} x {item.quantity}
                        </Typography>
                      ))}
                    </TableCell>
                    <TableCell align="right">{formatCurrency(order.totalAmount)}</TableCell>
                    <TableCell>
                      <Stack spacing={0.5}>
                        <Chip size="small" color={statusColor(order.status)} label={order.status} />
                        <Chip size="small" variant="outlined" label={order.paymentStatus} />
                      </Stack>
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="Simulate successful payment">
                        <span>
                          <IconButton color="success" onClick={() => simulatePayment(order, 'CARD')} disabled={order.paymentStatus === 'PAID'}>
                            <CheckCircleIcon />
                          </IconButton>
                        </span>
                      </Tooltip>
                      <Tooltip title="Simulate failed payment">
                        <span>
                          <IconButton color="warning" onClick={() => simulatePayment(order, 'FAIL_TEST')} disabled={order.paymentStatus === 'PAID'}>
                            <ErrorOutlineIcon />
                          </IconButton>
                        </span>
                      </Tooltip>
                      <Tooltip title="Fulfill order">
                        <span>
                          <IconButton onClick={() => transitionOrder(order, 'fulfill')} disabled={order.paymentStatus !== 'PAID' || order.status === 'FULFILLED'}>
                            <LocalShippingIcon />
                          </IconButton>
                        </span>
                      </Tooltip>
                      <Tooltip title="Cancel order">
                        <span>
                          <IconButton color="error" onClick={() => transitionOrder(order, 'cancel')} disabled={order.status === 'CANCELLED' || order.status === 'FULFILLED'}>
                            <CancelIcon />
                          </IconButton>
                        </span>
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
              loadOrders(nextPage, size);
            }}
            onRowsPerPageChange={(event) => {
              const nextSize = Number(event.target.value);
              setSize(nextSize);
              setPage(0);
              loadOrders(0, nextSize);
            }}
          />
        </CardContent>
      </Card>
    </Box>
  );
}

function statusColor(status) {
  if (status === 'PAID' || status === 'FULFILLED') {
    return 'success';
  }
  if (status === 'PAYMENT_FAILED') {
    return 'warning';
  }
  if (status === 'CANCELLED') {
    return 'default';
  }
  return 'primary';
}

function formatCurrency(value) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0));
}
