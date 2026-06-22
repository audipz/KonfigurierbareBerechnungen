import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';

import { CalculationModelSummary } from '../models';

@Component({
  selector: 'app-model-list-panel',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatListModule],
  template: `
    <mat-card class="panel">
      <mat-card-title>Modelle</mat-card-title>
      <mat-card-subtitle>Verfuegbare Berechnungsmodelle im aktuellen Mandanten</mat-card-subtitle>
      <mat-card-content>
        @if (models.length === 0) {
          <p>Keine Modelle vorhanden.</p>
        } @else {
          <mat-nav-list>
            @for (model of models; track model.id) {
              <a
                mat-list-item
                href="#"
                [class.active-item]="model.id === selectedModelId"
                (click)="select.emit(model.id); $event.preventDefault()"
              >
                <span matListItemTitle>{{ model.name }}</span>
                <span matListItemLine>{{ model.code }} · Versionen: {{ model.versionCount }}</span>
              </a>
            }
          </mat-nav-list>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .active-item {
        background: #eef5ff;
      }
    `,
  ],
})
export class ModelListPanelComponent {
  @Input({ required: true }) models: CalculationModelSummary[] = [];
  @Input() selectedModelId: string | null = null;
  @Output() select = new EventEmitter<string>();
}

