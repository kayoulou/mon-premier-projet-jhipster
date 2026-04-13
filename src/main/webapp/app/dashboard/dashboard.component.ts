import { Component, OnInit } from '@angular/core';
import { CommonModule }      from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { DashboardService, DashboardStats, RendezVousJour } from './dashboard.service';

interface JourCalendrier {
  numero: number;        // 1..31
  moisOffset: number;    // -1 = mois précédent, 0 = actuel, 1 = suivant
  aRdv: boolean;         // true si ce jour a au moins un RDV
  estAujourdhui: boolean;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {

  // ── Stats des cartes ─────────────────────────────
  stats: DashboardStats = {
    nbCliniques: 0,
    nbMedecins:  0,
    nbClients:   0,
    nbAnimaux:   0,
    nbRdvJour:   0,
  };

  // ── RDV du jour ──────────────────────────────────
  rdvDuJour: RendezVousJour[] = [];
  chargement = true;
  erreur = false;

  // ── Calendrier ───────────────────────────────────
  dateActuelle   = new Date();          // date d'aujourd'hui
  moisAffiche    = new Date();          // mois affiché dans le calendrier
  joursCalendrier: JourCalendrier[][] = []; // tableau de semaines

  // Noms des jours et mois en français
  readonly nomJours  = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
  readonly nomMois   = [
    'Janvier','Février','Mars','Avril','Mai','Juin',
    'Juillet','Août','Septembre','Octobre','Novembre','Décembre'
  ];

  // ── Menu latéral ─────────────────────────────────
  readonly menuItems = [
    { label: 'Dashboard',    icon: '⊞',  route: '/dashboard',   actif: true  },
    { label: 'Cliniques',    icon: '🏥', route: '/clinique',    actif: false },
    { label: 'Médecins',     icon: '👨‍⚕️', route: '/medecin',    actif: false },
    { label: 'Clients',      icon: '👤', route: '/client',      actif: false },
    { label: 'Animaux',      icon: '🐾', route: '/animal',      actif: false },
    { label: 'Rendez-vous',  icon: '📅', route: '/rendez-vous', actif: false },
  ];

  constructor(
    private dashboardService: DashboardService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.construireCalendrier();
    this.chargerDonnees();
  }

  // ── Charge stats + RDV du jour ───────────────────
  chargerDonnees(): void {
    this.chargement = true;
    this.erreur = false;

    // Stats (compteurs des cartes)
    this.dashboardService.getStats().subscribe({
      next:  (stats) => { this.stats = stats; },
      error: (err)   => { console.error('Erreur stats', err); this.erreur = true; }
    });

    // RDV du jour (tableau en bas)
    this.dashboardService.getRdvDuJour().subscribe({
      next:  (rdvs) => { this.rdvDuJour = rdvs; this.chargement = false; },
      error: (err)  => { console.error('Erreur RDV', err); this.chargement = false; }
    });
  }

  // ── Navigation calendrier ────────────────────────
  moisPrecedent(): void {
    this.moisAffiche = new Date(
      this.moisAffiche.getFullYear(),
      this.moisAffiche.getMonth() - 1,
      1
    );
    this.construireCalendrier();
  }

  moisSuivant(): void {
    this.moisAffiche = new Date(
      this.moisAffiche.getFullYear(),
      this.moisAffiche.getMonth() + 1,
      1
    );
    this.construireCalendrier();
  }

  // ── Construit la grille du calendrier ────────────
  construireCalendrier(): void {
    const annee = this.moisAffiche.getFullYear();
    const mois  = this.moisAffiche.getMonth();       // 0-11

    // 1er jour du mois (0=Dim, 1=Lun... → on convertit pour commencer Lundi)
    const premierJour = new Date(annee, mois, 1);
    let jourSemaine = premierJour.getDay(); // 0=Dim
    jourSemaine = jourSemaine === 0 ? 6 : jourSemaine - 1; // 0=Lun..6=Dim

    const nbJoursMois = new Date(annee, mois + 1, 0).getDate();
    const nbJoursMoisPrecedent = new Date(annee, mois, 0).getDate();

    const aujourd = this.dateActuelle;
    const jours: JourCalendrier[] = [];

    // Jours du mois précédent pour remplir la 1ère semaine
    for (let i = jourSemaine - 1; i >= 0; i--) {
      jours.push({
        numero: nbJoursMoisPrecedent - i,
        moisOffset: -1,
        aRdv: false,
        estAujourdhui: false
      });
    }

    // Jours du mois actuel
    for (let d = 1; d <= nbJoursMois; d++) {
      const estAujourdhui =
        d === aujourd.getDate() &&
        mois  === aujourd.getMonth() &&
        annee === aujourd.getFullYear();

      jours.push({
        numero: d,
        moisOffset: 0,
        aRdv: false,
        estAujourdhui
      });
    }

    // Jours du mois suivant pour compléter la dernière semaine
    const reste = 7 - (jours.length % 7);
    if (reste < 7) {
      for (let d = 1; d <= reste; d++) {
        jours.push({ numero: d, moisOffset: 1, aRdv: false, estAujourdhui: false });
      }
    }

    // Découpe en semaines de 7 jours
    this.joursCalendrier = [];
    for (let i = 0; i < jours.length; i += 7) {
      this.joursCalendrier.push(jours.slice(i, i + 7));
    }
  }

  // ── Getters pratiques ────────────────────────────
  get titreCalendrier(): string {
    return `${this.nomMois[this.moisAffiche.getMonth()]} ${this.moisAffiche.getFullYear()}`;
  }

  get dateAujourdhuiFormatee(): string {
    return `${this.nomJours[(this.dateActuelle.getDay() + 6) % 7]}
            ${this.dateActuelle.getDate()}
            ${this.nomMois[this.dateActuelle.getMonth()]}
            ${this.dateActuelle.getFullYear()}`;
  }

  // ── Navigation vers une entité ───────────────────
  naviguer(route: string): void {
    this.router.navigate([route]);
  }
}
