/**
 * Dashboard Overview Component
 */
import React, { useEffect, useState } from 'react';
import { Grid, Card, CardContent, Typography, Box } from '@mui/material';
import { Error as ErrorIcon, Warning as WarningIcon, Info as InfoIcon } from '@mui/icons-material';
import { dashboardService } from '../../services/dashboardService';
import { DashboardOverview as DashboardOverviewType, Severity } from '../../types';
import { useWebSocket } from '../../hooks/useWebSocket';

export const DashboardOverview: React.FC = () => {
  const [overview, setOverview] = useState<DashboardOverviewType | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadOverview();
  }, []);

  // WebSocket으로 실시간 업데이트
  useWebSocket('/topic/dashboard', (notification) => {
    if (notification.type === 'DASHBOARD_UPDATE') {
      setOverview(notification.data);
    }
  });

  const loadOverview = async () => {
    try {
      const response = await dashboardService.getOverview();
      setOverview(response.data);
    } catch (error) {
      console.error('Failed to load dashboard overview:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <Typography>Loading...</Typography>;
  }

  if (!overview) {
    return <Typography>No data available</Typography>;
  }

  return (
    <Box sx={{ flexGrow: 1 }}>
      <Grid container spacing={3}>
        {/* Open Incidents */}
        <Grid item xs={12} md={3}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" justifyContent="space-between">
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Open Incidents
                  </Typography>
                  <Typography variant="h3">
                    {overview.openIncidents}
                  </Typography>
                </Box>
                <InfoIcon sx={{ fontSize: 48, color: 'info.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Critical Incidents */}
        <Grid item xs={12} md={3}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" justifyContent="space-between">
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Critical
                  </Typography>
                  <Typography variant="h3" color="error">
                    {overview.criticalIncidents}
                  </Typography>
                </Box>
                <ErrorIcon sx={{ fontSize: 48, color: 'error.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* High Incidents */}
        <Grid item xs={12} md={3}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" justifyContent="space-between">
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    High
                  </Typography>
                  <Typography variant="h3" color="warning.main">
                    {overview.highIncidents}
                  </Typography>
                </Box>
                <WarningIcon sx={{ fontSize: 48, color: 'warning.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Today's Incidents */}
        <Grid item xs={12} md={3}>
          <Card>
            <CardContent>
              <Box display="flex" alignItems="center" justifyContent="space-between">
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Today's Total
                  </Typography>
                  <Typography variant="h3">
                    {overview.totalIncidentsToday}
                  </Typography>
                </Box>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Incidents by Severity */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Incidents by Severity
              </Typography>
              <Box>
                {Object.entries(overview.incidentsBySeverity || {}).map(([severity, count]) => (
                  <Box key={severity} display="flex" justifyContent="space-between" mb={1}>
                    <Typography>{severity}</Typography>
                    <Typography fontWeight="bold">{count}</Typography>
                  </Box>
                ))}
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Incidents by Service */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Incidents by Service
              </Typography>
              <Box>
                {Object.entries(overview.incidentsByService || {}).map(([service, count]) => (
                  <Box key={service} display="flex" justifyContent="space-between" mb={1}>
                    <Typography>{service}</Typography>
                    <Typography fontWeight="bold">{count}</Typography>
                  </Box>
                ))}
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};
