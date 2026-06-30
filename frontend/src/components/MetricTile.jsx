import { Card, CardContent, Typography } from '@mui/material';

export default function MetricTile({ label, value, helper, color = 'primary.main' }) {
  return (
    <Card sx={{ borderRadius: 1 }}>
      <CardContent>
        <Typography variant="body2" color="text.secondary">
          {label}
        </Typography>
        <Typography variant="h4" sx={{ color, mt: 0.75 }}>
          {value}
        </Typography>
        <Typography variant="caption" color="text.secondary">
          {helper}
        </Typography>
      </CardContent>
    </Card>
  );
}
