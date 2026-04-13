import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { IClient } from '../client.model';

@Component({
  selector: 'jhi-client-detail',
  templateUrl: './client-detail.html',
  imports: [FontAwesomeModule, Alert, AlertError, RouterLink],
})
export class ClientDetail {
  readonly client = input<IClient | null>(null);

  previousState(): void {
    globalThis.history.back();
  }
}
