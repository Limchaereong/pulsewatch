/**
 * Incident List Component
 */
import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import {
  Box,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  Pagination,
  CircularProgress,
  Typography
} from '@mui/material';
import { RootState, AppDispatch } from '../../store';
import { fetchIncidents, addIncident, updateIncidentStatus } from '../../store/incidentsSlice';
import { Incident, Severity, IncidentStatus } from '../../types';
import { useWebSocket } from '../../hooks/useWebSocket';

const getSeverityColor = (severity: Severity): 'error' | 'warning' | 'info' | 'success' => {
  switch (severity) {
    case Severity.CRITICAL:
      return 'error';
    case Severity.HIGH:
      return 'warning';
    case Severity.MEDIUM:
      return 'info';
    case Severity.LOW:
      return 'success';
    default:
      return 'info';
  }
};

const getStatusColor = (status: IncidentStatus): 'error' | 'warning' | 'info' | 'success' => {
  switch (status) {
    case IncidentStatus.OPEN:
      return 'error';
    case IncidentStatus.INVESTIGATING:
      return 'warning';
    case IncidentStatus.RESOLVED:
      return 'success';
    case IncidentStatus.CLOSED:
      return 'info';
    default:
      return 'info';
  }
};

const formatTimestamp = (timestamp: string): string => {
  const date = new Date(timestamp);
  return date.toLocaleString();
};

export const IncidentList: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { incidents, loading, totalPages, currentPage } = useSelector(
    (state: RootState) => state.incidents
  );

  const [page, setPage] = useState(0);

  useEffect(() => {
    dispatch(fetchIncidents({ page, size: 20 }));
  }, [dispatch, page]);

  // WebSocket 실시간 업데이트
  useWebSocket('/topic/incidents', (notification) => {
    if (notification.type === 'NEW_INCIDENT') {
      handleNewIncident(notification.data);
    } else if (notification.type === 'INCIDENT_STATUS_CHANGED') {
      dispatch(updateIncidentStatus({
        incidentId: notification.data.incidentId,
        status: notification.data.status
      }));
    }
  });

  const handleNewIncident = (incident: Incident) => {
    dispatch(addIncident(incident));

    // 브라우저 알림
    if (Notification.permission === 'granted') {
      new Notification('새 Incident 발생', {
        body: `${incident.serviceId} - ${incident.patternType}`,
        icon: '/favicon.ico'
      });
    } else if (Notification.permission !== 'denied') {
      Notification.requestPermission();
    }
  };

  const handlePageChange = (event: React.ChangeEvent<unknown>, value: number) => {
    setPage(value - 1);
  };

  if (loading && incidents.length === 0) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="400px">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box>
      <Typography variant="h5" gutterBottom>
        Incidents
      </Typography>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Severity</TableCell>
              <TableCell>Service</TableCell>
              <TableCell>API</TableCell>
              <TableCell>Pattern</TableCell>
              <TableCell>Detected At</TableCell>
              <TableCell>Status</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {incidents.map((incident) => (
              <TableRow key={incident.incidentId} hover>
                <TableCell>
                  <Chip
                    label={incident.severity}
                    color={getSeverityColor(incident.severity)}
                    size="small"
                  />
                </TableCell>
                <TableCell>{incident.serviceId}</TableCell>
                <TableCell>{incident.apiName}</TableCell>
                <TableCell>{incident.patternType}</TableCell>
                <TableCell>{formatTimestamp(incident.detectedAt)}</TableCell>
                <TableCell>
                  <Chip
                    label={incident.status}
                    color={getStatusColor(incident.status)}
                    size="small"
                    variant="outlined"
                  />
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Box display="flex" justifyContent="center" mt={3}>
        <Pagination
          count={totalPages}
          page={page + 1}
          onChange={handlePageChange}
          color="primary"
        />
      </Box>
    </Box>
  );
};
