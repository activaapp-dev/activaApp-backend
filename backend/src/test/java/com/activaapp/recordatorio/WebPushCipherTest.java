package com.activaapp.recordatorio;

import com.activaapp.recordatorio.push.EcUtil;
import com.activaapp.recordatorio.push.WebPushCipher;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class WebPushCipherTest {

    private final WebPushCipher cifrador = new WebPushCipher();

    @Test
    void cifradoEsDescifrablePorElSuscriptor() throws Exception {
        KeyPair suscriptor = PushTestKeys.generarPar();
        String p256dh = PushTestKeys.clavePublica(suscriptor);
        String auth = PushTestKeys.auth();
        String mensaje = "{\"title\":\"Caminar 20 min\",\"body\":\"Hora de caminar\"}";

        byte[] cifrado = cifrador.cifrar(mensaje.getBytes(StandardCharsets.UTF_8), p256dh, auth);

        byte[] salt = Arrays.copyOfRange(cifrado, 0, 16);
        int longitudRegistro = ((cifrado[16] & 0xff) << 24)
                | ((cifrado[17] & 0xff) << 16)
                | ((cifrado[18] & 0xff) << 8)
                | (cifrado[19] & 0xff);
        int longitudClave = cifrado[20] & 0xff;
        byte[] claveServidor = Arrays.copyOfRange(cifrado, 21, 21 + longitudClave);
        byte[] textoCifrado = Arrays.copyOfRange(cifrado, 21 + longitudClave, cifrado.length);

        assertThat(longitudRegistro).isEqualTo(mensaje.length() + 1);
        assertThat(longitudClave).isEqualTo(65);

        KeyAgreement acuerdo = KeyAgreement.getInstance("ECDH");
        acuerdo.init(suscriptor.getPrivate());
        acuerdo.doPhase(EcUtil.publicKeyFromUncompressed(claveServidor), true);
        byte[] compartido = acuerdo.generateSecret();

        byte[] info = concatenar("WebPush: info\0".getBytes(StandardCharsets.US_ASCII),
                PushTestKeys.punto(suscriptor), claveServidor);
        byte[] ikm = EcUtil.hkdf(compartido, EcUtil.decodeBase64Url(auth), info, 32);
        byte[] cek = EcUtil.hkdf(ikm, salt, "Content-Encoding: aes128gcm\0".getBytes(StandardCharsets.US_ASCII), 16);
        byte[] nonce = EcUtil.hkdf(ikm, salt, "Content-Encoding: nonce\0".getBytes(StandardCharsets.US_ASCII), 12);

        Cipher descifrador = Cipher.getInstance("AES/GCM/NoPadding");
        descifrador.init(Cipher.DECRYPT_MODE, new SecretKeySpec(cek, "AES"), new GCMParameterSpec(128, nonce));
        byte[] plano = descifrador.doFinal(textoCifrado);

        assertThat(plano[plano.length - 1]).isEqualTo((byte) 0x02);
        assertThat(new String(Arrays.copyOf(plano, plano.length - 1), StandardCharsets.UTF_8)).isEqualTo(mensaje);
    }

    private static byte[] concatenar(byte[]... partes) {
        java.io.ByteArrayOutputStream salida = new java.io.ByteArrayOutputStream();
        for (byte[] parte : partes) {
            salida.writeBytes(parte);
        }
        return salida.toByteArray();
    }
}
