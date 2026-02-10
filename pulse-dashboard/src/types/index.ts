/**
 * PulseWatch Dashboard Types
 */

export enum Severity {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

export enum IncidentStatus {
  OPEN = 'OPEN',
  INVESTIGATING = 'INVESTIGATING',
  RESOLVED = 'RESOLVED',
  CLOSED = 'CLOSED'
}

export enum PatternType {
  ERROR_SPIKE = 'ERROR_SPIKE',
  LATENCY_DEGRADATION = 'LATENCY_DEGRADATION',
  THROUGHPUT_DROP = 'THROUGHPUT_DROP',
  CASCADING_FAILURE = 'CASCADING_FAILURE'
}

export interface Incident {
  incidentId: string;
  serviceId: string;
  apiName: string;
  patternType: PatternType;
  severity: Severity;
  status: IncidentStatus;
  detectedAt: string;
  resolvedAt?: string;
  description: string;
}

export interface IncidentDetail extends Incident {
  triggerMetrics: Record<string, any>;
  assignedTo?: string;
  resolution?: string;
  escalationLevel?: number;
}

export interface DashboardOverview {
  openIncidents: number;
  criticalIncidents: number;
  highIncidents: number;
  totalIncidentsToday: number;
  incidentsBySeverity: Record<Severity, number>;
  incidentsByService: Record<string, number>;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

export interface IncidentSearchParams {
  page?: number;
  size?: number;
  serviceId?: string;
  status?: IncidentStatus;
  severity?: Severity;
  sort?: string;
}

export interface WebSocketMessage {
  type: string;
  data: any;
  timestamp: string;
}
