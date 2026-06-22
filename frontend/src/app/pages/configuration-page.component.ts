import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';

import { ModelCreatePanelComponent } from '../components/model-create-panel.component';
import { ModelListPanelComponent } from '../components/model-list-panel.component';
import { ModelWorkbenchService } from '../model-workbench.service';

@Component({
  selector: 'app-configuration-page',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatCardModule,
    MatListModule,
    ModelCreatePanelComponent,
    ModelListPanelComponent,
  ],
  template: `
    <section class="grid">
      <app-model-create-panel [createForm]="createForm" [loading]="state.loading()" (create)="createModel()"></app-model-create-panel>

      <app-model-list-panel
        [models]="state.models()"
        [selectedModelId]="state.selectedModelId()"
        (select)="state.loadModel($event)"
      ></app-model-list-panel>

      <mat-card class="panel wide">
        <mat-card-title>Konfiguration</mat-card-title>
        <mat-card-subtitle>Szenario auswaehlen und zu Datentypen/Formeln wechseln</mat-card-subtitle>
        <mat-card-content>
          @if (state.selectedModel(); as model) {
            <p><strong>{{ model.name }}</strong> · {{ model.code }}</p>
            <div class="version-actions">
              @for (version of model.versions; track version.id) {
                <button
                  mat-stroked-button
                  type="button"
                  [color]="version.versionNumber === state.selectedVersionNumber() ? 'primary' : undefined"
                  (click)="state.selectVersion(version.versionNumber)"
                >
                  V{{ version.versionNumber }}
                </button>
              }
            </div>

            @if (state.currentVersion(); as version) {
              <h3>Szenarien</h3>
              @if (version.scenarios.length === 0) {
                <p>Keine Szenarien vorhanden.</p>
              } @else {
                <mat-nav-list>
                  @for (scenario of version.scenarios; track scenario.code) {
                    <a
                      mat-list-item
                      href="#"
                      [class.active-item]="scenario.code === state.selectedScenarioCode()"
                      (click)="selectScenario(scenario.code); $event.preventDefault()"
                    >
                      <span matListItemTitle>{{ scenario.code }}</span>
                      <span matListItemLine>{{ scenario.name }}</span>
                    </a>
                  }
                </mat-nav-list>
              }

              <div class="action-row">
                <button mat-flat-button color="primary" type="button" [disabled]="!canNavigate()" (click)="goToEditor()">
                  Datentypen & Formeln bearbeiten
                </button>
                <button mat-stroked-button color="primary" type="button" [disabled]="!canNavigate()" (click)="goToCalculation()">
                  Zur Berechnungsseite
                </button>
              </div>
            }
          } @else {
            <p>Bitte zuerst ein Modell auswaehlen.</p>
          }
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 20px;
      }
      .wide {
        grid-column: 1 / -1;
      }
      .action-row,
      .version-actions {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
        margin: 10px 0;
      }
      .active-item {
        background: #eef5ff;
      }
      @media (max-width: 1000px) {
        .grid {
          grid-template-columns: 1fr;
        }
        .wide {
          grid-column: auto;
        }
      }
    `,
  ],
})
export class ConfigurationPageComponent {
  readonly state = inject(ModelWorkbenchService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly createForm = this.fb.nonNullable.group({
    code: ['demo-modell', Validators.required],
    name: ['Foerdermittel-Kalkulation', Validators.required],
    tenantId: ['default', Validators.required],
    description: ['Beispielmodell fuer Foerderquote, Eigenmittel und Restfinanzierung'],
  });

  readonly canNavigate = computed(() => !!this.state.selectedModel() && !!this.state.currentVersion());

  constructor() {
    if (this.state.models().length === 0) {
      void this.state.refreshModels('default');
    }
  }

  async createModel(): Promise<void> {
    const value = this.createForm.getRawValue();
    await this.state.createModel(value.code, value.name, value.tenantId, value.description ?? '');
    this.createForm.patchValue({
      code: `${value.code}-v2`,
      name: `${value.name} Variante`,
    });
  }

  selectScenario(code: string): void {
    this.state.selectScenario(code);
  }

  goToEditor(): void {
    void this.router.navigate(['/editor']);
  }

  goToCalculation(): void {
    void this.router.navigate(['/calculate']);
  }
}

