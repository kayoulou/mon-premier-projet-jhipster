import { IClient, NewClient } from './client.model';

export const sampleWithRequiredData: IClient = {
  id: 16289,
  nom: 'du côté de chialer oh',
  prenom: 'à même ailleurs partenaire',
  telephone: '+33 486690225',
};

export const sampleWithPartialData: IClient = {
  id: 13585,
  nom: 'pendant que au lieu de',
  prenom: 'ha jusqu’à ce que cependant',
  adresse: 'pendant glouglou enfiler',
  telephone: '0490093882',
};

export const sampleWithFullData: IClient = {
  id: 31496,
  nom: 'bzzz lectorat séculaire',
  prenom: 'tellement de peur que',
  adresse: 'diplomate',
  telephone: '+33 259588688',
};

export const sampleWithNewData: NewClient = {
  nom: 'tôt à la merci',
  prenom: 'infime tranquille',
  telephone: '+33 691076038',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
