import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Exploitation, JeuDonnees, JeuPublic, Metadonnee, Producteur, Statut, Visibilite } from './models';

// Every call goes through the Gateway (relative URLs: dev proxy locally, nginx in production).
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // ---- Producteurs ----
  producteurs() { return this.http.get<Producteur[]>('/api/producteurs'); }
  producteur(id: number) { return this.http.get<Producteur>(`/api/producteurs/${id}`); }
  ajouterProducteur(p: { nom: string; email: string; region: string; role: string }) {
    return this.http.post('/api/producteurs', p, { responseType: 'text' });
  }
  changerStatut(id: number, statut: Statut) {
    return this.http.put(`/api/producteurs/${id}/statut`, null, { params: { statut }, responseType: 'text' });
  }
  changerConsentement(id: number, niveau: Visibilite) {
    return this.http.put(`/api/producteurs/${id}/consentement`, null, { params: { niveau }, responseType: 'text' });
  }
  supprimerProducteur(id: number) { return this.http.delete(`/api/producteurs/${id}`, { responseType: 'text' }); }

  // ---- Exploitations ----
  exploitations(producteurId: number) { return this.http.get<Exploitation[]>(`/api/exploitations/producteur/${producteurId}`); }
  ajouterExploitation(e: { typeCulture: string; superficie: number; producteurId: number }) {
    return this.http.post('/api/exploitations', { typeCulture: e.typeCulture, superficie: e.superficie, producteur: { id: e.producteurId } }, { responseType: 'text' });
  }
  supprimerExploitation(id: number) { return this.http.delete(`/api/exploitations/${id}`, { responseType: 'text' }); }

  // ---- Jeux de donnees (producer and admin side) ----
  jeux() { return this.http.get<JeuDonnees[]>('/api/jeux'); }
  jeuxProducteur(producteurId: number) { return this.http.get<JeuDonnees[]>(`/api/jeux/producteur/${producteurId}`); }
  ajouterJeu(j: { titre: string; description: string; format: string; producteurId: number; visibilite: Visibilite }) {
    return this.http.post('/api/jeux', j, { responseType: 'text' });
  }
  modifierJeu(id: number, j: { titre: string; description: string; format: string; visibilite: Visibilite }) {
    return this.http.put(`/api/jeux/${id}`, j, { responseType: 'text' });
  }
  supprimerJeu(id: number) { return this.http.delete(`/api/jeux/${id}`, { responseType: 'text' }); }
  synchroniser(producteurId: number) {
    return this.http.put(`/api/jeux/producteur/${producteurId}/synchroniser`, null, { responseType: 'text' });
  }
  metadonnees(jeuId: number) { return this.http.get<Metadonnee[]>(`/api/metadonnees/jeu/${jeuId}`); }
  ajouterMetadonnee(m: { cle: string; valeur: string; jeuDonneesId: number }) {
    return this.http.post('/api/metadonnees', { cle: m.cle, valeur: m.valeur, jeuDonnees: { id: m.jeuDonneesId } }, { responseType: 'text' });
  }

  // ---- Read-only API (public, and partner with the X-API-KEY header added by the interceptor) ----
  publicDatasets() { return this.http.get<JeuPublic[]>('/public/datasets', { params: { size: 100 } }); }
  publicDataset(id: number) { return this.http.get<JeuPublic>(`/public/datasets/${id}`); }
  publicMetadata(id: number) { return this.http.get<Metadonnee[]>(`/public/datasets/${id}/metadata`); }
  partnerDatasets() { return this.http.get<JeuPublic[]>('/partner/datasets', { params: { size: 100 } }); }
  partnerDataset(id: number) { return this.http.get<JeuPublic>(`/partner/datasets/${id}`); }
  partnerMetadata(id: number) { return this.http.get<Metadonnee[]>(`/partner/datasets/${id}/metadata`); }
}