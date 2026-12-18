package com.fabioluisaf.starter.imagem;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoImagem {
  PNG("image/png"),
  JPEG("image/jpeg"),
  GIF("image/gif"),
  WEBP("image/webp");

  private static final byte[] ASSINATURA_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
  private static final byte[] ASSINATURA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

  private final String mimeType;

  public static Optional<TipoImagem> detectar(byte[] conteudo) {
    if (comecaCom(conteudo, 0, ASSINATURA_PNG)) {
      return Optional.of(PNG);
    }

    if (comecaCom(conteudo, 0, ASSINATURA_JPEG)) {
      return Optional.of(JPEG);
    }

    if (comecaCom(conteudo, 0, ascii("GIF87a")) || comecaCom(conteudo, 0, ascii("GIF89a"))) {
      return Optional.of(GIF);
    }

    if (comecaCom(conteudo, 0, ascii("RIFF")) && comecaCom(conteudo, 8, ascii("WEBP"))) {
      return Optional.of(WEBP);
    }

    return Optional.empty();
  }

  private static byte[] ascii(String texto) {
    return texto.getBytes(StandardCharsets.US_ASCII);
  }

  private static boolean comecaCom(byte[] conteudo, int posicao, byte[] assinatura) {
    return conteudo.length >= posicao + assinatura.length
        && Arrays.equals(
            conteudo, posicao, posicao + assinatura.length, assinatura, 0, assinatura.length);
  }
}
