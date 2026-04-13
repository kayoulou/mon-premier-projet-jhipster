import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, forkJoin } from 'rxjs';
import { map } from 'rxjs/operators';

export interface DashboardStats {
  nbCliniques: number;
  nbMedecins: number;
  nbClients: number;
  nbAnimaux: number;
  nbRdvJour: number;
}

export interface RendezVousJour {
  id: number;
  date: string;
  heure: string;
  motif: string;
  animal?: { id: number; nom: string; espece: string };
  medecin?: { id: number; nom: string; prenom: string };
  clinique?: { id: number; nom: string };
}

@Injectable({ providedIn: 'root' })
export class DashboardService {

  constructor(private http: HttpClient) {}

  // Récupère toutes les stats en un seul appel groupé (forkJoin)
  // forkJoin lance les 5 appels EN PARALLÈLE et attend que tous aient répondu
  getStats(): Observable<DashboardStats> {
    const today = new Date().toISOString().split('T')[0]; // "2026-04-10"

    return forkJoin({
      cliniques: this.http.get<any[]>('/api/cliniques?size=1&page=0', { observe: 'response' })
        .pipe(map(r => Number(r.headers.get('X-Total-Count') ?? 0))),

      medecins: this.http.get<any[]>('/api/medecins?size=1&page=0', { observe: 'response' })
        .pipe(map(r => Number(r.headers.get('X-Total-Count') ?? 0))),

      clients: this.http.get<any[]>('/api/clients?size=1&page=0', { observe: 'response' })
        .pipe(map(r => Number(r.headers.get('X-Total-Count') ?? 0))),

      animaux: this.http.get<any[]>('/api/animals?size=1&page=0', { observe: 'response' })
        .pipe(map(r => Number(r.headers.get('X-Total-Count') ?? 0))),

      rdvJour: this.http.get<any[]>(`/api/rendez-vous?date.equals=${today}&size=1&page=0`, { observe: 'response' })
        .pipe(map(r => Number(r.headers.get('X-Total-Count') ?? 0))),

    }).pipe(
      map(results => ({
        nbCliniques: results.cliniques,
        nbMedecins:  results.medecins,
        nbClients:   results.clients,
        nbAnimaux:   results.animaux,
        nbRdvJour:   results.rdvJour,
      }))
    );
  }

  // Récupère les RDV du jour avec les détails (animal, médecin, clinique)
  getRdvDuJour(): Observable<RendezVousJour[]> {
    const today = new Date().toISOString().split('T')[0];
    return this.http.get<RendezVousJour[]>(
      `/api/rendez-vous?date.equals=${today}&size=50&sort=heure,asc`
    );
  }
}
