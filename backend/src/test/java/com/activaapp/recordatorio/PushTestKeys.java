package com.activaapp.recordatorio;

import com.activaapp.recordatorio.push.EcUtil;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.ECPublicKey;

public final class PushTestKeys {

    private PushTestKeys() {
    }

    public static KeyPair generarPar() throws GeneralSecurityException {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("EC");
        generador.initialize(EcUtil.p256Spec());
        return generador.generateKeyPair();
    }

    public static String clavePublica(KeyPair par) {
        return EcUtil.encodeBase64Url(punto(par));
    }

    public static byte[] punto(KeyPair par) {
        return EcUtil.uncompressed((ECPublicKey) par.getPublic());
    }

    public static String auth() {
        byte[] secreto = new byte[16];
        new SecureRandom().nextBytes(secreto);
        return EcUtil.encodeBase64Url(secreto);
    }
}
