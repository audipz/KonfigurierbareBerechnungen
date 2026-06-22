import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatTabsModule } from '@angular/material/tabs';

import { ModelWorkbenchService } from '../model-workbench.service';

@Component({
  selector: 'app-scenario-editor-page',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatTabsModule,
  ],
  template: `
    <mat-card class="panel">
      <mat-card-title>Szenario-Editor</mat-card-title>
      <mat-card-subtitle>Datentypen und Formeln fuer das ausgewaehlte Szenario pflegen</mat-card-subtitle>
      <mat-card-content>
        @if (state.selectedModel(); as model) {
          <p>
            <strong>{{ model.name }}</strong> · Version {{ state.selectedVersionNumber() }} · Szenario
            <strong>{{ state.selectedScenarioCode() }}</strong>
          </p>

          <mat-form-field appearance="outline" class="note-field">
            <mat-label>Versionsnotiz</mat-label>
            <input matInput [value]="state.editorNotes()" (input)="state.editorNotes.set($any($event.target).value)" />
          </mat-form-field>

          <mat-tab-group>
            <mat-tab label="Datentypen">
              <div class="editor-grid">
                @for (variable of state.editorVariables(); track $index) {
                  <mat-card class="editor-card">
                    <mat-card-content>
                      <div class="editor-row editor-row-wide">
                        <mat-form-field appearance="outline">
                          <mat-label>Code</mat-label>
                          <input matInput [value]="variable.code" (input)="state.updateVariable($index, 'code', $any($event.target).value)" />
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>Name</mat-label>
                          <input matInput [value]="variable.name" (input)="state.updateVariable($index, 'name', $any($event.target).value)" />
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>Typ</mat-label>
                          <mat-select [value]="variable.kind" (valueChange)="state.updateVariable($index, 'kind', $event)">
                            <mat-option value="INPUT">INPUT</mat-option>
                            <mat-option value="DERIVED">DERIVED</mat-option>
                            <mat-option value="OUTPUT">OUTPUT</mat-option>
                          </mat-select>
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>ValueType</mat-label>
                          <mat-select [value]="variable.valueType" (valueChange)="state.updateVariable($index, 'valueType', $event)">
                            <mat-option value="DECIMAL">DECIMAL</mat-option>
                            <mat-option value="INTEGER">INTEGER</mat-option>
                            <mat-option value="STRING">STRING</mat-option>
                          </mat-select>
                        </mat-form-field>
                        <button mat-stroked-button color="warn" type="button" (click)="state.removeVariable($index)">Entfernen</button>
                      </div>
                    </mat-card-content>
                  </mat-card>
                }
              </div>
              <button mat-stroked-button type="button" (click)="state.addVariable()">Datentyp/Variable hinzufuegen</button>
            </mat-tab>

            <mat-tab label="Formeln">
              <div class="editor-grid">
                @for (formula of state.editorFormulas(); track $index) {
                  <mat-card class="editor-card">
                    <mat-card-content>
                      <div class="editor-row editor-row-wide">
                        <mat-form-field appearance="outline">
                          <mat-label>Zielvariable</mat-label>
                          <input matInput [value]="formula.targetVariableCode" (input)="state.updateFormula($index, 'targetVariableCode', $any($event.target).value)" />
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>Formel</mat-label>
                          <input matInput [value]="formula.expression" (input)="state.updateFormula($index, 'expression', $any($event.target).value)" />
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>Szenario</mat-label>
                          <input matInput [value]="formula.scenarioCode ?? ''" (input)="state.updateFormula($index, 'scenarioCode', $any($event.target).value || null)" />
                        </mat-form-field>
                        <mat-form-field appearance="outline">
                          <mat-label>Sortierung</mat-label>
                          <input matInput type="number" [value]="formula.sortOrder" #sortInput (input)="state.updateFormula($index, 'sortOrder', sortInput.valueAsNumber)" />
                        </mat-form-field>
                        <button mat-stroked-button color="warn" type="button" (click)="state.removeFormula($index)">Entfernen</button>
                      </div>
                    </mat-card-content>
                  </mat-card>
                }
              </div>
              <button mat-stroked-button type="button" (click)="state.addFormula()">Formel hinzufuegen</button>
            </mat-tab>
          </mat-tab-group>

          <div class="action-row">
            <button mat-stroked-button color="primary" type="button" [disabled]="state.loading()" (click)="save()">Als neue Version speichern</button>
            <button mat-flat-button color="accent" type="button" [disabled]="state.loading()" (click)="saveAndGoToCalculate()">Speichern und zur Berechnung</button>
            <button mat-button type="button" (click)="goToConfig()">Zurueck zur Konfiguration</button>
          </div>
        } @else {
          <p>Kein Modell geladen. Bitte erst in die Konfiguration wechseln.</p>
          <button mat-flat-button color="primary" type="button" (click)="goToConfig()">Zur Konfiguration</button>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .note-field {
        width: 100%;
        max-width: 560px;
      }
      .editor-grid {
        display: grid;
        gap: 12px;
        margin: 12px 0;
      }
      .editor-card {
        background: #fbfdff;
      }
      .editor-row {
        display: grid;
        grid-template-columns: repeat(3, minmax(0, 1fr)) auto;
        gap: 12px;
        align-items: center;
      }
      .editor-row-wide {
        grid-template-columns: repeat(4, minmax(0, 1fr)) auto;
      }
      .action-row {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
        margin-top: 16px;
      }
      @media (max-width: 1000px) {
        .editor-row,
        .editor-row-wide {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class ScenarioEditorPageComponent {
  readonly state = inject(ModelWorkbenchService);
  private readonly router = inject(Router);

  readonly hasLoadedModel = computed(() => !!this.state.selectedModel());

  async save(): Promise<void> {
    await this.state.saveAsNewVersion();
  }

  async saveAndGoToCalculate(): Promise<void> {
    await this.state.saveAsNewVersion();
    void this.router.navigate(['/calculate']);
  }

  goToConfig(): void {
    void this.router.navigate(['/config']);
  }
}

