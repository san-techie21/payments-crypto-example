package bank.payments.partner;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import javax.crypto.KEM;

/** The pilot that replaces the partner key agreement with ML-KEM (FIPS 203). Needs Java 24 or newer. */
public final class QuantumSafeChannel {

    private final KeyPair keys;

    public QuantumSafeChannel() throws GeneralSecurityException {
        this.keys = KeyPairGenerator.getInstance("ML-KEM-768").generateKeyPair();
    }

    public byte[] publicKey() {
        return keys.getPublic().getEncoded();
    }

    public KEM.Encapsulated encapsulate(PublicKey partner) throws GeneralSecurityException {
        return KEM.getInstance("ML-KEM-768").newEncapsulator(partner).encapsulate();
    }
}
