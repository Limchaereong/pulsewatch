/**
 * Dashboard API Service
 */
import api from './api';
import { DashboardOverview } from '../types';

export const dashboardService = {
  /**
   * Dashboard 개요 조회
   */
  getOverview: () => {
    return api.get<DashboardOverview>('/dashboard/overview');
  },

  /**
   * 서비스별 통계 조회
   */
  getServiceStats: () => {
    return api.get<Record<string, any>>('/dashboard/service-stats');
  }
};
