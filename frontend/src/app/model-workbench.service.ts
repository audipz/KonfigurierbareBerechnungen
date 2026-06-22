import { Injectable, computed, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { ApiService } from './api.service';
import {
  CalculationExecutionRequest,
  CalculationModelDetail,
  CalculationModelRequest,
  CalculationModelSummary,
  CalculationRunResponse,
  FormulaDefinition,
  ModelVersionDetail,
  ModelVersionRequestPayload,
  ScenarioDefinition,
  ValidationResponse,
  VariableDefinition,
} from './models';

@Injectable({ providedIn: 'root' })
export class ModelWorkbenchService {
  readonly title = 'Konfigurierbare Berechnungsengine';
  readonly subtitle = 'Routing fuer Konfiguration, Szenario-Editor und Berechnung';

  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly info = signal<string | null>(null);

  readonly models = signal<CalculationModelSummary[]>([]);
  readonly selectedModel = signal<CalculationModelDetail | null>(null);
  readonly selectedVersionNumber = signal<number>(1);
  readonly selectedScenarioCode = signal<string>('DEFAULT');

  readonly validation = signal<ValidationResponse | null>(null);
  readonly lastRun = signal<CalculationRunResponse | null>(null);
  readonly inputValues = signal<Record<string, number>>({});

  readonly editorScenarios = signal<ScenarioDefinition[]>([]);
  readonly editorVariables = signal<VariableDefinition[]>([]);
  readonly editorFormulas = signal<FormulaDefinition[]>([]);
  readonly editorNotes = signal('');

  readonly currentVersion = computed(() => {
    const model = this.selectedModel();
    const versionNumber = this.selectedVersionNumber();
    if (!model) {
      return null;
    }
    return model.versions.find((version) => version.versionNumber === versionNumber) ?? model.versions[0] ?? null;
  });

  readonly selectedModelId = computed(() => this.selectedModel()?.id ?? null);

  readonly inputFields = computed(() => {
    const version = this.currentVersion();
    return (version?.variables ?? []).filter((variable) => variable.kind === 'INPUT');
  });

  constructor(private readonly api: ApiService) {}

  async refreshModels(tenantId = 'default', selectFirst = true): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const models = await firstValueFrom(this.api.getModels(tenantId));
      this.models.set(models);

      if (selectFirst && models.length > 0) {
        await this.loadModel(models[0].id);
      } else if (models.length === 0) {
        this.selectedModel.set(null);
        this.selectedVersionNumber.set(1);
        this.inputValues.set({});
      }
    } catch (error) {
      this.error.set(this.asMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  async loadModel(modelId: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const model = await firstValueFrom(this.api.getModel(modelId));
      this.selectedModel.set(model);
      const latestVersion = model.versions.at(-1) ?? null;
      this.selectedVersionNumber.set(latestVersion?.versionNumber ?? 1);
      this.selectedScenarioCode.set(latestVersion?.scenarios[0]?.code ?? 'DEFAULT');
      this.resetInputValues(latestVersion);
      this.seedEditorFromVersion(latestVersion);
      this.validation.set(null);
      this.lastRun.set(null);
      this.info.set(`Modell ${model.name} geladen`);
    } catch (error) {
      this.error.set(this.asMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  selectScenario(scenarioCode: string): void {
    this.selectedScenarioCode.set(scenarioCode);
  }

  selectVersion(versionNumber: number): void {
    this.selectedVersionNumber.set(versionNumber);
    const version = this.currentVersion();
    this.resetInputValues(version);
    this.seedEditorFromVersion(version);
    this.validation.set(null);
    this.lastRun.set(null);
    this.selectedScenarioCode.set(version?.scenarios[0]?.code ?? 'DEFAULT');
  }

  setInputValue(code: string, value: number): void {
    this.inputValues.update((current) => ({
      ...current,
      [code]: Number.isFinite(value) ? value : 0,
    }));
  }

  async createModel(code: string, name: string, tenantId: string, description: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const request: CalculationModelRequest = {
        code,
        name,
        tenantId,
        description,
        initialVersion: this.createDefaultInitialVersion(),
      };
      const created = await firstValueFrom(this.api.createModel(request));
      this.info.set(`Modell ${created.name} angelegt`);
      await this.refreshModels(tenantId, false);
      await this.loadModel(created.id);
    } catch (error) {
      this.error.set(this.asMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  async validateSelectedVersion(): Promise<void> {
    const model = this.selectedModel();
    const versionNumber = this.selectedVersionNumber();
    if (!model) {
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    try {
      const result = await firstValueFrom(this.api.validateVersion(model.id, versionNumber));
      this.validation.set(result);
      this.info.set(result.valid ? 'Validierung erfolgreich' : 'Validierung meldet Fehler');
    } catch (error) {
      this.error.set(this.asMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  async executeSelectedVersion(tenantId: string): Promise<void> {
    const model = this.selectedModel();
    const versionNumber = this.selectedVersionNumber();
    if (!model) {
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    try {
      const request: CalculationExecutionRequest = {
        tenantId,
        scenarioCode: this.selectedScenarioCode(),
        inputValues: this.inputValues(),
      };
      const result = await firstValueFrom(this.api.execute(model.id, versionNumber, request));
      this.lastRun.set(result);
      this.info.set('Berechnung erfolgreich ausgefuehrt');
    } catch (error) {
      this.error.set(this.asMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  updateScenario(index: number, key: keyof ScenarioDefinition, value: string | boolean): void {
    this.editorScenarios.update((items) =>
      items.map((item, current) => (current === index ? { ...item, [key]: value } : item)),
    );
  }

  addScenario(): void {
    this.editorScenarios.update((items) => [
      ...items,
      {
        code: `S${items.length + 1}`,
        name: `Szenario ${items.length + 1}`,
        description: '',
        active: true,
      },
    ]);
  }

  removeScenario(index: number): void {
    this.editorScenarios.update((items) => items.filter((_, current) => current !== index));
  }

  updateVariable(index: number, key: keyof VariableDefinition, value: string | boolean): void {
    this.editorVariables.update((items) =>
      items.map((item, current) => (current === index ? { ...item, [key]: value } : item)),
    );
  }

  addVariable(): void {
    const next = this.editorVariables().length + 1;
    this.editorVariables.update((items) => [
      ...items,
      {
        code: `VAR_${next}`,
        name: `Variable ${next}`,
        kind: 'INPUT',
        valueType: 'DECIMAL',
        required: true,
        description: '',
      },
    ]);
  }

  removeVariable(index: number): void {
    this.editorVariables.update((items) => items.filter((_, current) => current !== index));
  }

  updateFormula(index: number, key: keyof FormulaDefinition, value: string | number | null): void {
    this.editorFormulas.update((items) =>
      items.map((item, current) => (current === index ? { ...item, [key]: value } : item)),
    );
  }

  addFormula(): void {
    const next = this.editorFormulas().length + 1;
    this.editorFormulas.update((items) => [
      ...items,
      {
        scenarioCode: this.selectedScenarioCode(),
        targetVariableCode: '',
        expression: '',
        sortOrder: next,
        description: '',
      },
    ]);
  }

  removeFormula(index: number): void {
    this.editorFormulas.update((items) => items.filter((_, current) => current !== index));
  }

  async saveAsNewVersion(): Promise<boolean> {
    return this.persistNewVersion(false);
  }

  async saveAsNewVersionAndExecute(tenantId: string): Promise<void> {
    const saved = await this.persistNewVersion(true);
    if (!saved) {
      return;
    }
    await this.executeSelectedVersion(tenantId);
  }

  private async persistNewVersion(silentInfo: boolean): Promise<boolean> {
    const model = this.selectedModel();
    if (!model) {
      return false;
    }

    this.loading.set(true);
    this.error.set(null);
    try {
      const payload: ModelVersionRequestPayload = {
        notes: this.editorNotes() || 'Version aus UI-Editor',
        scenarios: this.editorScenarios(),
        variables: this.editorVariables(),
        formulas: this.editorFormulas(),
      };
      await firstValueFrom(this.api.createVersionWithPayload(model.id, payload));
      await this.loadModel(model.id);
      if (!silentInfo) {
        this.info.set('Neue Version gespeichert');
      }
      return true;
    } catch (error) {
      this.error.set(this.asMessage(error));
      return false;
    } finally {
      this.loading.set(false);
    }
  }

  private resetInputValues(version: ModelVersionDetail | null): void {
    const nextValues: Record<string, number> = {};
    for (const field of version?.variables ?? []) {
      if (field.kind === 'INPUT') {
        nextValues[field.code] = this.inputValues()[field.code] ?? 0;
      }
    }
    this.inputValues.set(nextValues);
  }

  private seedEditorFromVersion(version: ModelVersionDetail | null): void {
    this.editorScenarios.set((version?.scenarios ?? []).map((item) => ({ ...item })));
    this.editorVariables.set((version?.variables ?? []).map((item) => ({ ...item })));
    this.editorFormulas.set((version?.formulas ?? []).map((item) => ({ ...item })));
    this.editorNotes.set(version?.notes ?? '');
  }

  private createDefaultInitialVersion(): ModelVersionRequestPayload {
    return {
      notes: 'Initiale Demo-Version',
      scenarios: [{ code: 'DEFAULT', name: 'Standard', description: 'Standard-Szenario', active: true }],
      variables: [
        { code: 'GESAMTAUSGABEN', name: 'Gesamtausgaben', kind: 'INPUT', valueType: 'DECIMAL', required: true, description: 'Alle Kosten des Projekts' },
        { code: 'FOERDERMITTEL', name: 'Foerdermittel', kind: 'INPUT', valueType: 'DECIMAL', required: true, description: 'Zuschuesse und Foerderungen' },
        { code: 'KOFINANZIERUNG', name: 'Kofinanzierung', kind: 'INPUT', valueType: 'DECIMAL', required: true, description: 'Weitere Finanzierung' },
        { code: 'EIGENMITTEL', name: 'Eigenmittel', kind: 'OUTPUT', valueType: 'DECIMAL', required: true, description: 'Vom Traeger aufzubringender Anteil' },
        { code: 'FOERDERQUOTE', name: 'Foerderquote', kind: 'OUTPUT', valueType: 'DECIMAL', required: true, description: 'Foerdermittelanteil an den Gesamtausgaben' },
        { code: 'RESTFINANZIERUNG', name: 'Restfinanzierung', kind: 'OUTPUT', valueType: 'DECIMAL', required: true, description: 'Offener Finanzierungsbedarf' },
      ],
      formulas: [
        { scenarioCode: null, targetVariableCode: 'EIGENMITTEL', expression: 'GESAMTAUSGABEN - FOERDERMITTEL - KOFINANZIERUNG', sortOrder: 1, description: 'Eigenmittel berechnen' },
        { scenarioCode: null, targetVariableCode: 'FOERDERQUOTE', expression: 'FOERDERMITTEL / GESAMTAUSGABEN', sortOrder: 2, description: 'Foerderquote berechnen' },
        { scenarioCode: null, targetVariableCode: 'RESTFINANZIERUNG', expression: 'GESAMTAUSGABEN - FOERDERMITTEL - EIGENMITTEL', sortOrder: 3, description: 'Restfinanzierung berechnen' },
      ],
    };
  }

  private asMessage(error: unknown): string {
    if (error instanceof Error) {
      return error.message;
    }
    return 'Unbekannter Fehler';
  }
}

