import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import dayjs from 'dayjs/esm';

import { IRendezVous, NewRendezVous } from '../rendez-vous.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IRendezVous for edit and NewRendezVousFormGroupInput for create.
 */
type RendezVousFormGroupInput = IRendezVous | PartialWithRequiredKeyOf<NewRendezVous>;

type RendezVousFormDefaults = Pick<NewRendezVous, 'id'>;

type RendezVousFormGroupContent = {
  id: FormControl<IRendezVous['id'] | NewRendezVous['id']>;
  date: FormControl<IRendezVous['date']>;
  heure: FormControl<IRendezVous['heure']>;
  motif: FormControl<IRendezVous['motif']>;
  animal: FormControl<IRendezVous['animal']>;
  medecin: FormControl<IRendezVous['medecin']>;
  clinique: FormControl<IRendezVous['clinique']>;
};

export type RendezVousFormGroup = FormGroup<RendezVousFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RendezVousFormService {
  createRendezVousFormGroup(rendezVous?: RendezVousFormGroupInput): RendezVousFormGroup {
    const rendezVousRawValue = {
      ...this.getFormDefaults(),
      ...(rendezVous ?? { id: null }),
    };
    return new FormGroup<RendezVousFormGroupContent>({
      id: new FormControl(
        { value: rendezVousRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      date: new FormControl(rendezVousRawValue.date, {
        validators: [
          Validators.required,
          control => {
            if (control.value) {
              const selectedDate = dayjs(control.value);
              const today = dayjs().startOf('day');
              if (selectedDate.isBefore(today)) {
                return { dateInPast: true };
              }
            }
            return null;
          },
        ],
      }),
      heure: new FormControl(rendezVousRawValue.heure, {
        validators: [
          Validators.required,
          control => {
            if (control.value && control.parent) {
              const dateControl = control.parent.get('date');
              if (dateControl?.value) {
                const selectedDate = dayjs(dateControl.value);
                const today = dayjs().startOf('day');
                if (selectedDate.isSame(today, 'day')) {
                  const [h, m] = control.value.split(':').map(Number);
                  if (!isNaN(h) && !isNaN(m)) {
                    const appointmentTime = dayjs().hour(h).minute(m).second(0);
                    if (appointmentTime.isBefore(dayjs())) {
                      return { timeInPast: true };
                    }
                  }
                }
              }
            }
            return null;
          },
        ],
      }),
      motif: new FormControl(rendezVousRawValue.motif),
      animal: new FormControl(rendezVousRawValue.animal, {
        validators: [Validators.required],
      }),
      medecin: new FormControl(rendezVousRawValue.medecin, {
        validators: [Validators.required],
      }),
      clinique: new FormControl(rendezVousRawValue.clinique, {
        validators: [Validators.required],
      }),
    });
  }

  getRendezVous(form: RendezVousFormGroup): IRendezVous | NewRendezVous {
    return form.getRawValue() as IRendezVous | NewRendezVous;
  }

  resetForm(form: RendezVousFormGroup, rendezVous: RendezVousFormGroupInput): void {
    const rendezVousRawValue = { ...this.getFormDefaults(), ...rendezVous };
    form.reset({
      ...rendezVousRawValue,
      id: { value: rendezVousRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): RendezVousFormDefaults {
    return {
      id: null,
    };
  }
}
