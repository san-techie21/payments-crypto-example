package bank.payments.partner;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import javax.crypto.KeyAgreement;

/** Agrees a session key with a partner bank (elliptic-curve Diffie-Hellman). */
public final class PartnerChannel {

    private final KeyPair keys;

    public PartnerChannel() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp384r1"));
        this.keys = generator.generateKeyPair();
    }

    public byte[] publicKey() {
        return keys.getPublic().getEncoded();
    }

    public byte[] sessionKey(PublicKey partner) throws GeneralSecurityException {
        KeyAgreement agreement = KeyAgreement.getInstance("ECDH");
        agreement.init(keys.getPrivate());
        agreement.doPhase(partner, true);
        return MessageDigest.getInstance("SHA-256").digest(agreement.generateSecret());
    }
}
