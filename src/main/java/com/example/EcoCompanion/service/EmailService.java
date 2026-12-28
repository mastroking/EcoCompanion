package com.example.EcoCompanion.service;

import com.example.EcoCompanion.config.EcoProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Invio email (voci 13, 14, 37, 86). Pronto da attivare: finche' eco.mail.enabled e' false o SMTP
 * non e' configurato, il contenuto (link compresi) viene solo loggato, cosi' in dev si puo'
 * comunque provare reset password e verifica email.
 */
@Service
public class EmailService {

  private static final Logger log = LoggerFactory.getLogger(EmailService.class);

  private final EcoProperties properties;
  private final ObjectProvider<JavaMailSender> mailSenderProvider;

  public EmailService(
      EcoProperties properties, ObjectProvider<JavaMailSender> mailSenderProvider) {
    this.properties = properties;
    this.mailSenderProvider = mailSenderProvider;
  }

  public void invia(String destinatario, String oggetto, String corpo) {
    JavaMailSender sender = mailSenderProvider.getIfAvailable();
    if (!properties.getMail().isEnabled() || sender == null) {
      log.info(
          "[email non inviata: SMTP non attivo] a={} oggetto={} corpo={}",
          destinatario,
          oggetto,
          corpo);
      return;
    }
    try {
      SimpleMailMessage messaggio = new SimpleMailMessage();
      messaggio.setFrom(properties.getMail().getFrom());
      messaggio.setTo(destinatario);
      messaggio.setSubject(oggetto);
      messaggio.setText(corpo);
      sender.send(messaggio);
    } catch (RuntimeException e) {
      log.error("Invio email fallito verso {}", destinatario, e);
    }
  }

  public void inviaResetPassword(String email, String token) {
    String link = properties.getMail().getBaseUrl() + "/login.html?resetToken=" + token;
    invia(
        email,
        "EcoCompanion: reimposta la password",
        "Hai chiesto di reimpostare la password.\n"
            + "Apri questo link entro 1 ora: "
            + link
            + "\nSe non sei stato tu, ignora questa email.");
  }

  public void inviaVerificaEmail(String email, String token) {
    String link = properties.getMail().getBaseUrl() + "/login.html?verificaToken=" + token;
    invia(
        email,
        "EcoCompanion: verifica la tua email",
        "Benvenuto in EcoCompanion!\n"
            + "Verifica la tua email aprendo questo link entro 24 ore: "
            + link);
  }

  public void inviaConfermaRiscatto(
      String email, String nomePremio, String codice, int puntiSpesi) {
    invia(
        email,
        "EcoCompanion: riscatto confermato",
        "Hai riscattato \""
            + nomePremio
            + "\" per "
            + puntiSpesi
            + " punti.\nCodice di ritiro: "
            + codice
            + "\nLo trovi anche nella pagina profilo, con il QR code.");
  }

  public void inviaAvvisoScadenzaPunti(String email, int punti, String dataScadenza) {
    invia(
        email,
        "EcoCompanion: punti in scadenza",
        "Hai "
            + punti
            + " punti che scadono il "
            + dataScadenza
            + ". Usali per un premio o donali a una causa ambientale prima che scadano.");
  }
}
