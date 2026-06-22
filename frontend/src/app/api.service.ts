import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import {
  CalculationExecutionRequest,
  CalculationModelDetail,
  CalculationModelRequest,
  CalculationModelSummary,
  CalculationRunResponse,
  ModelVersionRequestPayload,
  ModelVersionDetail,
  ValidationResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8081/api';

  getModels(tenantId?: string) {
    const url = tenantId ? `${this.baseUrl}/models?tenantId=${encodeURIComponent(tenantId)}` : `${this.baseUrl}/models`;
    return this.http.get<CalculationModelSummary[]>(url);
  }

  getModel(modelId: string) {
    return this.http.get<CalculationModelDetail>(`${this.baseUrl}/models/${modelId}`);
  }

  createModel(request: CalculationModelRequest) {
    return this.http.post<CalculationModelDetail>(`${this.baseUrl}/models`, request);
  }

  updateModel(modelId: string, payload: { name: string; description: string }) {
    return this.http.put<CalculationModelDetail>(`${this.baseUrl}/models/${modelId}`, payload);
  }

  createVersion(modelId: string) {
    return this.http.post(`${this.baseUrl}/models/${modelId}/versions`, null);
  }

  createVersionWithPayload(modelId: string, payload: ModelVersionRequestPayload) {
    return this.http.post<ModelVersionDetail>(`${this.baseUrl}/models/${modelId}/versions`, payload);
  }

  validateVersion(modelId: string, versionNumber: number) {
    return this.http.post<ValidationResponse>(`${this.baseUrl}/models/${modelId}/versions/${versionNumber}/validate`, {});
  }

  execute(modelId: string, versionNumber: number, request: CalculationExecutionRequest) {
    return this.http.post<CalculationRunResponse>(`${this.baseUrl}/models/${modelId}/versions/${versionNumber}/execute`, request);
  }

  getRun(runId: string) {
    return this.http.get<CalculationRunResponse>(`${this.baseUrl}/runs/${runId}`);
  }
}

