import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import { ModelWorkbenchService } from '../model-workbench.service';

@Component({
  selector: 'app-calculation-page',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <mat-card class="panel">
      <mat-card-title>Berechnung</mat-card-title>
      <mat-card-subtitle>Logik auswaehlen und Eingabewerte berechnen</mat-card-subtitle>
      <mat-card-content>
        @if (state.selectedModel(); as model) {
          <p><strong>{{ model.name }}</strong> · Version {{ state.selectedVersionNumber() }}</p>

          <div class="controls">
            <mat-form-field appearance="outline">
              <mat-label>Mandant</mat-label>
              <input matInput [value]="tenantId" (input)="tenantId = $any($event.target).value" />
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Logik / Szenario</mat-label>
              <mat-select [value]="state.selectedScenarioCode()" (valueChange)="state.selectScenario($event)">
                @for (scenario of state.currentVersion()?.scenarios ?? []; track scenario.code) {
                  <mat-option [value]="scenario.code">{{ scenario.code }} · {{ scenario.name }}</mat-option>
                }
              </mat-select>
            </mat-form-field>
          </div>

          <h3>Eingabewerte</h3>
          <div class="input-grid">
            @for (field of state.inputFields(); track field.code) {
              <mat-form-field appearance="outline">
                <mat-label>{{ field.name }}</mat-label>
                <input
                  matInput
                  type="number"
                  [value]="state.inputValues()[field.code]"
                  #inputBox
                  (input)="state.setInputValue(field.code, inputBox.valueAsNumber)"
                />
              </mat-form-field>
            }
          </div>

          <div class="action-row">
            <button mat-stroked-button color="primary" type="button" [disabled]="state.loading()" (click)="validate()">Validieren</button>
            <button mat-flat-button color="primary" type="button" [disabled]="state.loading()" (click)="execute()">Berechnen</button>
            <button mat-button type="button" (click)="goToEditor()">Zu Datentypen/Formeln</button>
          </div>

          @if (state.validation(); as check) {
            <section class="result-block">
              <h3>Validierung</h3>
              <p [class.success-text]="check.valid" [class.error-text]="!check.valid">
                {{ check.valid ? 'Validierung erfolgreich' : 'Validierung fehlgeschlagen' }}
              </p>
              @if (check.errors.length > 0) {
                <ul>
                  @for (item of check.errors; track item) {
                    <li>{{ item }}</li>
                  }
                </ul>
              }
            </section>
          }

          @if (state.lastRun(); as run) {
            <section class="result-block">
              <h3>Ergebnisse</h3>
              <p>Run {{ run.runId }} · Status: {{ run.status }}</p>
              <div class="result-grid">
                @for (result of run.results; track result.variableCode) {
                  <mat-card class="result-card">
                    <mat-card-title>{{ result.variableCode }}</mat-card-title>
                    <mat-card-content>{{ result.numericValue ?? result.textualValue }}</mat-card-content>
                  </mat-card>
                }
              </div>
            </section>
          }
        } @else {
          <p>Kein Modell geladen. Bitte zuerst ein Szenario in der Konfiguration auswaehlen.</p>
          <button mat-flat-button color="primary" type="button" (click)="goToConfig()">Zur Konfiguration</button>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .controls {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 16px;
      }
      .input-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
        gap: 16px;
      }
      .action-row {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
        margin: 16px 0;
      }
      .result-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
        gap: 12px;
      }
      .result-card {
        background: #f8fbff;
      }
      .success-text {
        color: #2e7d32;
      }
      .error-text {
        color: #c62828;
      }
      @media (max-width: 1000px) {
        .controls {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class CalculationPageComponent {
  readonly state = inject(ModelWorkbenchService);
  private readonly router = inject(Router);

  readonly hasLoadedModel = computed(() => !!this.state.selectedModel());

  tenantId = 'default';

  async validate(): Promise<void> {
    await this.state.validateSelectedVersion();
  }

  async execute(): Promise<void> {
    await this.state.executeSelectedVersion(this.tenantId);
  }

  goToConfig(): void {
    void this.router.navigate(['/config']);
  }

  goToEditor(): void {
    void this.router.navigate(['/editor']);
  }
}

