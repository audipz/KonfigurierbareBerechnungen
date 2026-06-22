import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

@Component({
  selector: 'app-model-create-panel',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <mat-card class="panel">
      <mat-card-title>Neues Modell</mat-card-title>
      <mat-card-subtitle>Ein einfacher Startpunkt fuer neue Berechnungsmodelle</mat-card-subtitle>
      <mat-card-content [formGroup]="createForm" class="form-grid">
        <mat-form-field appearance="outline">
          <mat-label>Modellcode</mat-label>
          <input matInput formControlName="code" />
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Name</mat-label>
          <input matInput formControlName="name" />
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Mandant</mat-label>
          <input matInput formControlName="tenantId" />
        </mat-form-field>

        <mat-form-field appearance="outline" class="span-2">
          <mat-label>Beschreibung</mat-label>
          <textarea matInput rows="3" formControlName="description"></textarea>
        </mat-form-field>

        <button
          mat-raised-button
          color="primary"
          type="button"
          class="span-2"
          [disabled]="createForm.invalid || loading"
          (click)="create.emit()"
        >
          Demo-Modell speichern
        </button>
      </mat-card-content>
    </mat-card>
  `,
})
export class ModelCreatePanelComponent {
  @Input({ required: true }) createForm!: FormGroup;
  @Input() loading = false;
  @Output() create = new EventEmitter<void>();
}

