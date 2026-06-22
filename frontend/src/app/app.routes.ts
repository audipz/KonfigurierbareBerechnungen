import { Routes } from '@angular/router';
import { CalculationPageComponent } from './pages/calculation-page.component';
import { ConfigurationPageComponent } from './pages/configuration-page.component';
import { ScenarioEditorPageComponent } from './pages/scenario-editor-page.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'config' },
  { path: 'config', component: ConfigurationPageComponent },
  { path: 'editor', component: ScenarioEditorPageComponent },
  { path: 'calculate', component: CalculationPageComponent },
  { path: '**', redirectTo: 'config' },
];
