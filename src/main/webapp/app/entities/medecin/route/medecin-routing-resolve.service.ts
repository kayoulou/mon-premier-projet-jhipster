import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { IMedecin } from '../medecin.model';
import { MedecinService } from '../service/medecin.service';

const medecinResolve = (route: ActivatedRouteSnapshot): Observable<null | IMedecin> => {
  const id = route.params.id;
  if (id) {
    const router = inject(Router);
    const service = inject(MedecinService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default medecinResolve;
