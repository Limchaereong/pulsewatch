/**
 * Incident API Service
 */
import api from './api';
import { Incident, IncidentDetail, IncidentSearchParams, PageResponse } from '../types';

export const incidentService = {
  /**
   * Incident 목록 조회
   */
  getIncidents: (params: IncidentSearchParams) => {
    return api.get<PageResponse<Incident>>('/incidents', { params });
  },

  /**
   * Incident 상세 조회
   */
  getIncidentDetail: (id: string) => {
    return api.get<IncidentDetail>(`/incidents/${id}`);
  },

  /**
   * Incident 해결 처리
   */
  resolveIncident: (id: string, resolution: string) => {
    return api.post(`/incidents/${id}/resolve`, { resolution });
  },

  /**
   * Incident 담당자 할당
   */
  assignIncident: (id: string, assignedTo: string) => {
    return api.post(`/incidents/${id}/assign`, { assignedTo });
  }
};
