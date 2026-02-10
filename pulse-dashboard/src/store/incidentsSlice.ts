/**
 * Incidents Redux Slice
 */
import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import { incidentService } from '../services/incidentService';
import { Incident, IncidentSearchParams, PageResponse } from '../types';

interface IncidentsState {
  incidents: Incident[];
  loading: boolean;
  error: string | null;
  totalPages: number;
  totalElements: number;
  currentPage: number;
}

const initialState: IncidentsState = {
  incidents: [],
  loading: false,
  error: null,
  totalPages: 0,
  totalElements: 0,
  currentPage: 0
};

// Async Thunks
export const fetchIncidents = createAsyncThunk(
  'incidents/fetchIncidents',
  async (params: IncidentSearchParams) => {
    const response = await incidentService.getIncidents(params);
    return response.data;
  }
);

// Slice
const incidentsSlice = createSlice({
  name: 'incidents',
  initialState,
  reducers: {
    addIncident: (state, action: PayloadAction<Incident>) => {
      state.incidents.unshift(action.payload);
      state.totalElements += 1;
    },
    updateIncidentStatus: (state, action: PayloadAction<{ incidentId: string; status: string }>) => {
      const incident = state.incidents.find(i => i.incidentId === action.payload.incidentId);
      if (incident) {
        incident.status = action.payload.status as any;
      }
    },
    clearError: (state) => {
      state.error = null;
    }
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchIncidents.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchIncidents.fulfilled, (state, action: PayloadAction<PageResponse<Incident>>) => {
        state.loading = false;
        state.incidents = action.payload.content;
        state.totalPages = action.payload.totalPages;
        state.totalElements = action.payload.totalElements;
        state.currentPage = action.payload.number;
      })
      .addCase(fetchIncidents.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch incidents';
      });
  }
});

export const { addIncident, updateIncidentStatus, clearError } = incidentsSlice.actions;
export default incidentsSlice.reducer;
