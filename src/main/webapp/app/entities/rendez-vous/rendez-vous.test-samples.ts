import dayjs from 'dayjs/esm';

import { IRendezVous, NewRendezVous } from './rendez-vous.model';

export const sampleWithRequiredData: IRendezVous = {
  id: 19768,
  date: dayjs('2026-04-13'),
  heure: 'apparemment',
};

export const sampleWithPartialData: IRendezVous = {
  id: 15665,
  date: dayjs('2026-04-13'),
  heure: 'incarner',
};

export const sampleWithFullData: IRendezVous = {
  id: 19313,
  date: dayjs('2026-04-12'),
  heure: 'psitt autrement via',
  motif: 'alors que',
};

export const sampleWithNewData: NewRendezVous = {
  date: dayjs('2026-04-13'),
  heure: 'hôte',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
