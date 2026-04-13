import { Component, OnInit } from '@angular/core';
import { CommonModule }       from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { DashboardService, DashboardStats, RendezVousJour } from './dashboard.service';

interface JourCalendrier {
  numero:       number;
  moisOffset:   number;   // -1 = mois précédent, 0 = actuel, 1 = suivant
  estAujourdhui: boolean;
  estPasse:     boolean;  // true si le jour est strictement avant aujourd'hui
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrl:    './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {

  // ── Statistiques ─────────────────────────────────
  stats: DashboardStats = {
    nbCliniques: 0, nbMedecins: 0,
    nbClients: 0,   nbAnimaux: 0, nbRdvJour: 0
  };
  chargementStats = true;

  // ── RDV du jour ──────────────────────────────────
  rdvDuJour:      RendezVousJour[] = [];
  chargementRdv   = true;

  // ── Calendrier ───────────────────────────────────
  readonly aujourd = new Date();
  moisAffiche      = new Date();
  joursCalendrier: JourCalendrier[][] = [];

  readonly nomJours = ['Lun','Mar','Mer','Jeu','Ven','Sam','Dim'];
  readonly nomMois  = [
    'Janvier','Février','Mars','Avril','Mai','Juin',
    'Juillet','Août','Septembre','Octobre','Novembre','Décembre'
  ];

  // ── Menu latéral ─────────────────────────────────
  readonly menuItems = [
    { label: 'Dashboard',   icon: '⊞',  route: '/dashboard'  },
    { label: 'Cliniques',   icon: '🏥', route: '/clinique'   },
    { label: 'Médecins',    icon: '🩺', route: '/medecin'    },
    { label: 'Clients',     icon: '👤', route: '/client'     },
    { label: 'Animaux',     icon: '🐾', route: '/animal'     },
    { label: 'Rendez-vous', icon: '📅', route: '/rendez-vous'},
  ];

  constructor(
    private dashboardService: DashboardService,
    public router: Router
  ) {}

  ngOnInit(): void {
    this.construireCalendrier();
    this.chargerStats();
    this.chargerRdvDuJour();
  }

  // ── Charge les compteurs ─────────────────────────
  chargerStats(): void {
    this.chargementStats = true;
    this.dashboardService.getStats().subscribe({
      next:  s => { this.stats = s; this.chargementStats = false; },
      error: e => { console.error(e); this.chargementStats = false; }
    });
  }

  // ── Charge les RDV du jour ───────────────────────
  chargerRdvDuJour(): void {
    this.chargementRdv = true;
    this.dashboardService.getRdvDuJour().subscribe({
      next:  rdvs => { this.rdvDuJour = rdvs; this.chargementRdv = false; },
      error: e    => { console.error(e);       this.chargementRdv = false; }
    });
  }

  // ── Navigation calendrier ────────────────────────
  moisPrecedent(): void {
    this.moisAffiche = new Date(
      this.moisAffiche.getFullYear(), this.moisAffiche.getMonth() - 1, 1
    );
    this.construireCalendrier();
  }
  moisSuivant(): void {
    this.moisAffiche = new Date(
      this.moisAffiche.getFullYear(), this.moisAffiche.getMonth() + 1, 1
    );
    this.construireCalendrier();
  }

  // ── Construit la grille du calendrier ────────────
  construireCalendrier(): void {
    const annee = this.moisAffiche.getFullYear();
    const mois  = this.moisAffiche.getMonth();
    const auj   = this.aujourd;

    // Minuit aujourd'hui pour comparer sans heure
    const aujMinuit = new Date(auj.getFullYear(), auj.getMonth(), auj.getDate());

    const premierJour  = new Date(annee, mois, 1);
    let   jourSemaine  = premierJour.getDay();
    jourSemaine = jourSemaine === 0 ? 6 : jourSemaine - 1; // lundi = 0

    const nbJoursMois      = new Date(annee, mois + 1, 0).getDate();
    const nbJoursMoisPrec  = new Date(annee, mois, 0).getDate();

    const jours: JourCalendrier[] = [];

    // Mois précédent
    for (let i = jourSemaine - 1; i >= 0; i--) {
      const d = new Date(annee, mois - 1, nbJoursMoisPrec - i);
      jours.push({
        numero: nbJoursMoisPrec - i,
        moisOffset: -1,
        estAujourdhui: false,
        estPasse: d < aujMinuit
      });
    }

    // Mois actuel
    for (let d = 1; d <= nbJoursMois; d++) {
      const date = new Date(annee, mois, d);
      jours.push({
        numero: d,
        moisOffset: 0,
        estAujourdhui:
          d === auj.getDate() &&
          mois  === auj.getMonth() &&
          annee === auj.getFullYear(),
        estPasse: date < aujMinuit
      });
    }

    // Mois suivant
    const reste = 7 - (jours.length % 7);
    if (reste < 7) {
      for (let d = 1; d <= reste; d++) {
        const date = new Date(annee, mois + 1, d);
        jours.push({ numero: d, moisOffset: 1, estAujourdhui: false, estPasse: date < aujMinuit });
      }
    }

    // Découpe en semaines
    this.joursCalendrier = [];
    for (let i = 0; i < jours.length; i += 7) {
      this.joursCalendrier.push(jours.slice(i, i + 7));
    }
  }

  // ── Getters ──────────────────────────────────────
  get titreCalendrier(): string {
    return `${this.nomMois[this.moisAffiche.getMonth()]} ${this.moisAffiche.getFullYear()}`;
  }

  get dateAujourdhuiFormatee(): string {
    const j = this.aujourd;
    return `${this.nomJours[(j.getDay() + 6) % 7]} ${j.getDate()} ${this.nomMois[j.getMonth()]} ${j.getFullYear()}`;
  }

  naviguer(route: string): void {
    this.router.navigate([route]);
  }
}
