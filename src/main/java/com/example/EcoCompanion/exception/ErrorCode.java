package com.example.EcoCompanion.exception;

/**
 * Codici errore stabili restituiti nel campo {@code code} di ogni risposta di errore (voce 54). Il
 * frontend puo' basarsi su questi valori, mai sul testo del messaggio.
 *
 * <ul>
 *   <li>VALIDAZIONE - dati di input non validi (400), dettagli per campo in {@code details}
 *   <li>CREDENZIALI_NON_VALIDE - username/password errati (401)
 *   <li>NON_AUTENTICATO - token assente o non valido (401)
 *   <li>ACCOUNT_BLOCCATO - troppi tentativi falliti, riprovare piu' tardi (423)
 *   <li>TOKEN_NON_VALIDO - refresh/reset/verifica scaduto, usato o revocato (401)
 *   <li>VIETATO - autenticato ma senza permessi, es. area admin (403)
 *   <li>NON_TROVATO - risorsa inesistente (404)
 *   <li>CONFLITTO - stato incompatibile con l'operazione (409)
 *   <li>PUNTI_INSUFFICIENTI - saldo troppo basso (409)
 *   <li>PREMIO_NON_DISPONIBILE - stock esaurito, inattivo o fuori periodo (409)
 *   <li>QUIZ_GIA_RISPOSTO - quiz del giorno gia' fatto (409)
 *   <li>TROPPE_RICHIESTE - rate limit superato (429)
 *   <li>ERRORE_INTERNO - errore imprevisto (500)
 * </ul>
 */
public enum ErrorCode {
  VALIDAZIONE,
  CREDENZIALI_NON_VALIDE,
  NON_AUTENTICATO,
  ACCOUNT_BLOCCATO,
  TOKEN_NON_VALIDO,
  VIETATO,
  NON_TROVATO,
  CONFLITTO,
  PUNTI_INSUFFICIENTI,
  PREMIO_NON_DISPONIBILE,
  QUIZ_GIA_RISPOSTO,
  TROPPE_RICHIESTE,
  ERRORE_INTERNO
}
