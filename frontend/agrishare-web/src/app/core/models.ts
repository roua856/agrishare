export type Visibilite = 'PRIVE' | 'PARTENAIRES' | 'PUBLIC';
export type Role = 'PRODUCTEUR' | 'PARTENAIRE' | 'ADMIN';
export type Statut = 'EN_ATTENTE' | 'ACTIF' | 'SUSPENDU';

export interface Producteur {
  id: number;
  nom: string;
  email: string;
  region: string;
  role: Role;
  statut: Statut;
  consentement: Visibilite;
  dateInscription: string;
}

export interface Exploitation {
  id: number;
  typeCulture: string;
  superficie: number;
  producteurId: number;
}

export interface JeuDonnees {
  id: number;
  titre: string;
  description: string | null;
  format: string | null;
  producteurId: number;
  visibilite: Visibilite;
  visibiliteEffective: Visibilite;
  datePublication: string;
}

// What the public and partner APIs return (no producer id).
export interface JeuPublic {
  id: number;
  titre: string;
  description: string | null;
  format: string | null;
  visibiliteEffective: Visibilite;
  datePublication: string;
}

export interface Metadonnee {
  id: number;
  cle: string;
  valeur: string;
  jeuDonneesId: number;
}

export interface Session {
  id: number;
  nom: string;
  email: string;
  role: Role;
}