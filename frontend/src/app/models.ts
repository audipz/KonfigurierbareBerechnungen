export interface CalculationModelSummary {
  id: string;
  code: string;
  name: string;
  tenantId: string;
  versionCount: number;
}

export interface CalculationModelDetail {
  id: string;
  code: string;
  name: string;
  description: string | null;
  tenantId: string;
  versions: ModelVersionDetail[];
}

export interface ModelVersionDetail {
  id: string;
  versionNumber: number;
  status: string;
  notes: string | null;
  scenarios: ScenarioDefinition[];
  variables: VariableDefinition[];
  formulas: FormulaDefinition[];
}

export interface ScenarioDefinition {
  code: string;
  name: string;
  description: string | null;
  active: boolean;
}

export interface VariableDefinition {
  code: string;
  name: string;
  kind: 'INPUT' | 'DERIVED' | 'OUTPUT';
  valueType: 'DECIMAL' | 'INTEGER' | 'STRING';
  required: boolean;
  description: string | null;
}

export interface FormulaDefinition {
  scenarioCode: string | null;
  targetVariableCode: string;
  expression: string;
  sortOrder: number;
  description: string | null;
}

export interface CalculationExecutionRequest {
  tenantId: string;
  scenarioCode: string;
  inputValues: Record<string, number>;
}

export interface CalculationResultItem {
  variableCode: string;
  numericValue: number | null;
  textualValue: string | null;
}

export interface CalculationRunResponse {
  runId: string;
  status: string;
  scenarioCode: string;
  results: CalculationResultItem[];
}

export interface ValidationResponse {
  valid: boolean;
  errors: string[];
}

export interface CalculationModelRequest {
  code: string;
  name: string;
  description: string;
  tenantId: string;
  initialVersion: ModelVersionRequestPayload;
}

export interface ModelVersionRequestPayload {
  notes: string;
  scenarios: ScenarioDefinition[];
  variables: VariableDefinition[];
  formulas: FormulaDefinition[];
}

