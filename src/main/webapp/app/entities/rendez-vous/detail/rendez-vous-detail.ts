import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IRendezVous } from '../rendez-vous.model';

@Component({
  selector: 'jhi-rendez-vous-detail',
  templateUrl: './rendez-vous-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, RouterLink, FormatMediumDatePipe],
})
export class RendezVousDetail {
  readonly rendezVous = input<IRendezVous | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
