import { Routes } from '@angular/router';

const routes: Routes = [

  {
    path: 'authority',
    data: { pageTitle: 'Authorities' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'UserManagements' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'clinique',
    data: { pageTitle: 'Cliniques' },
    loadChildren: () => import('./clinique/clinique.routes'),
  },
  {
    path: 'medecin',
    data: { pageTitle: 'Medecins' },
    loadChildren: () => import('./medecin/medecin.routes'),
  },
  {
    path: 'client',
    data: { pageTitle: 'Clients' },
    loadChildren: () => import('./client/client.routes'),
  },
  {
    path: 'animal',
    data: { pageTitle: 'Animals' },
    loadChildren: () => import('./animal/animal.routes'),
  },
  {
    path: 'rendez-vous',
    data: { pageTitle: 'RendezVouses' },
    loadChildren: () => import('./rendez-vous/rendez-vous.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
