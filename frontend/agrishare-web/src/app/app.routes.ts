import { Routes } from '@angular/router';
import { roleGuard } from './core/guards';
import { Catalogue } from './pages/catalogue';
import { ComingSoon } from './pages/coming-soon';
import { DatasetDetail } from './pages/dataset-detail';
import { Login } from './pages/login';
import { Portal } from './pages/portal';
import { Register } from './pages/register';

export const routes: Routes = [
  { path: '', component: Portal, title: 'AgriShare' },
  { path: 'login', component: Login, title: 'Login - AgriShare' },
  { path: 'register', component: Register, title: 'Register - AgriShare' },
  { path: 'catalogue', component: Catalogue, title: 'Catalogue - AgriShare' },
  { path: 'catalogue/:id', component: DatasetDetail, title: 'Dataset - AgriShare' },

  // Screens built in the next steps (guarded by role).
  { path: 'producer', canActivate: [roleGuard('PRODUCTEUR')], component: ComingSoon },
  { path: 'producer/:page', canActivate: [roleGuard('PRODUCTEUR')], component: ComingSoon },
  { path: 'partner/:page', canActivate: [roleGuard('PARTENAIRE')], component: ComingSoon },
  { path: 'admin', canActivate: [roleGuard('ADMIN')], component: ComingSoon },
  { path: 'admin/:page', canActivate: [roleGuard('ADMIN')], component: ComingSoon },

  { path: '**', redirectTo: '' },
];