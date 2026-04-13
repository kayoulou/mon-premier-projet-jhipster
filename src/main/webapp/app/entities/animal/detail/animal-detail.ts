import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IAnimal } from '../animal.model';

@Component({
  selector: 'jhi-animal-detail',
  templateUrl: './animal-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, RouterLink, FormatMediumDatePipe],
})
export class AnimalDetail {
  readonly animal = input<IAnimal | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
