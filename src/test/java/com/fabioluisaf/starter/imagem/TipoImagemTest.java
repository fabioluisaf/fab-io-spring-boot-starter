package com.fabioluisaf.starter.imagem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TipoImagemTest {

  @Test
  void detectaPelaAssinaturaDoConteudo() {
    final var png = new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0};
    final var jpeg = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0};

    assertEquals(Optional.of(TipoImagem.PNG), TipoImagem.detectar(png));
    assertEquals(Optional.of(TipoImagem.JPEG), TipoImagem.detectar(jpeg));
    assertEquals(Optional.of(TipoImagem.GIF), TipoImagem.detectar(ascii("GIF89a...")));
    assertEquals(Optional.of(TipoImagem.GIF), TipoImagem.detectar(ascii("GIF87a...")));
    assertEquals(Optional.of(TipoImagem.WEBP), TipoImagem.detectar(ascii("RIFF0000WEBPVP8 ")));
    assertEquals("image/webp", TipoImagem.WEBP.getMimeType());
  }

  @Test
  void naoDetectaConteudoDesconhecidoOuCurto() {
    assertTrue(TipoImagem.detectar(ascii("<svg></svg>")).isEmpty());
    assertTrue(TipoImagem.detectar(ascii("RIFF0000WAVE")).isEmpty());
    assertTrue(TipoImagem.detectar(new byte[] {(byte) 0xFF}).isEmpty());
    assertTrue(TipoImagem.detectar(new byte[0]).isEmpty());
  }

  private static byte[] ascii(String texto) {
    return texto.getBytes(StandardCharsets.US_ASCII);
  }
}
