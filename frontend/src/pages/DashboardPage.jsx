import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import GroupsIcon from '@mui/icons-material/Groups';
import PauseCircleIcon from '@mui/icons-material/PauseCircle';
import PersonOffIcon from '@mui/icons-material/PersonOff';
import VerifiedIcon from '@mui/icons-material/Verified';
import {
  Box,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Stack,
  Typography,
} from '@mui/material';
import { useEffect, useMemo, useState } from 'react';
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { api, apiError } from '../api/client.js';
import MetricTile from '../components/MetricTile.jsx';

const chartColors = ['#175cd3', '#0f766e', '#b54708', '#c2410c', '#6d5dfc', '#47677a'];

export default function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .get('/dashboard/summary')
      .then(({ data }) => setSummary(data))
      .catch((err) => setError(apiError(err)));
  }, []);

  const departmentData = useMemo(
    () => Object.entries(summary?.departmentCounts || {}).map(([name, value]) => ({ name, value })),
    [summary],
  );
  const statusData = useMemo(
    () => Object.entries(summary?.statusCounts || {}).map(([name, value]) => ({ name, value })),
    [summary],
  );

  if (!summary && !error) {
    return (
      <Box sx={{ display: 'grid', placeItems: 'center', minHeight: 320 }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box className="page-grid">
      <Box>
        <Typography variant="h4">Dashboard</Typography>
        <Typography color="text.secondary">Employee statistics, skills mix, and AI-generated HR insights.</Typography>
      </Box>

      {error && <Card sx={{ borderRadius: 1, p: 2, color: 'error.main' }}>{error}</Card>}

      {summary && (
        <>
          <Box className="metric-grid">
            <MetricTile label="Total Employees" value={summary.totalEmployees} helper="Across all departments" color="#175cd3" icon={<GroupsIcon />} />
            <MetricTile label="Active" value={summary.activeEmployees} helper="Currently available" color="#14804a" icon={<VerifiedIcon />} />
            <MetricTile label="On Leave" value={summary.onLeaveEmployees} helper="Planned absence" color="#b54708" icon={<PauseCircleIcon />} />
            <MetricTile label="Inactive" value={summary.inactiveEmployees} helper="Not active" color="#c2410c" icon={<PersonOffIcon />} />
          </Box>

          <Box className="dashboard-grid">
            <Card sx={{ borderRadius: 1 }}>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Department Distribution
                </Typography>
                <Box sx={{ height: 300 }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={departmentData}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} />
                      <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                      <YAxis allowDecimals={false} />
                      <Tooltip />
                      <Bar dataKey="value" radius={[4, 4, 0, 0]}>
                        {departmentData.map((entry, index) => (
                          <Cell key={entry.name} fill={chartColors[index % chartColors.length]} />
                        ))}
                      </Bar>
                    </BarChart>
                  </ResponsiveContainer>
                </Box>
              </CardContent>
            </Card>

            <Card sx={{ borderRadius: 1 }}>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Status Mix
                </Typography>
                <Box sx={{ height: 300 }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie data={statusData} dataKey="value" nameKey="name" innerRadius={70} outerRadius={110} paddingAngle={2}>
                        {statusData.map((entry, index) => (
                          <Cell key={entry.name} fill={chartColors[index % chartColors.length]} />
                        ))}
                      </Pie>
                      <Tooltip />
                    </PieChart>
                  </ResponsiveContainer>
                </Box>
              </CardContent>
            </Card>
          </Box>

          <Box className="dashboard-grid">
            <Card sx={{ borderRadius: 1 }}>
              <CardContent>
                <Stack direction="row" spacing={1} alignItems="center" sx={{ mb: 1.5 }}>
                  <AutoAwesomeIcon color="secondary" />
                  <Typography variant="h6">AI Insights</Typography>
                </Stack>
                <Typography sx={{ whiteSpace: 'pre-line' }}>{summary.aiInsights}</Typography>
              </CardContent>
            </Card>

            <Card sx={{ borderRadius: 1 }}>
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  Top Skills
                </Typography>
                <Stack direction="row" flexWrap="wrap" gap={1}>
                  {summary.topSkills.map((skill) => (
                    <Chip key={skill.skill} color="secondary" variant="outlined" label={`${skill.skill} (${skill.count})`} />
                  ))}
                </Stack>
              </CardContent>
            </Card>
          </Box>
        </>
      )}
    </Box>
  );
}
