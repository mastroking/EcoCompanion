package com.example.EcoCompanion.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

/** Genera il QR code del codice riscatto come SVG (voce 33), senza dipendenze grafiche. */
@Service
public class QrCodeService {

  public String qrSvg(String contenuto, int dimensione) {
    try {
      BitMatrix matrice = new QRCodeWriter().encode(contenuto, BarcodeFormat.QR_CODE, 0, 0);
      int larghezza = matrice.getWidth();
      int altezza = matrice.getHeight();
      StringBuilder svg = new StringBuilder();
      svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"")
          .append(dimensione)
          .append("\" height=\"")
          .append(dimensione)
          .append("\" viewBox=\"0 0 ")
          .append(larghezza)
          .append(' ')
          .append(altezza)
          .append("\" role=\"img\" aria-label=\"QR code riscatto\">");
      svg.append("<rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/>");
      svg.append("<path fill=\"#000000\" d=\"");
      for (int y = 0; y < altezza; y++) {
        for (int x = 0; x < larghezza; x++) {
          if (matrice.get(x, y)) {
            svg.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
          }
        }
      }
      svg.append("\"/></svg>");
      return svg.toString();
    } catch (WriterException e) {
      throw new IllegalStateException("Impossibile generare il QR code", e);
    }
  }
}
