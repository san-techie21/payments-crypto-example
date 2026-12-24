package bank.payments.signing;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;

/** Signs payment instructions before they leave for the clearing house. */
public final class PaymentInstructionSigner {

    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    private final KeyPair keys;

    public PaymentInstructionSigner() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        this.keys = generator.generateKeyPair();
    }

    public byte[] sign(byte[] instruction) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(keys.getPrivate());
        signature.update(instruction);
        return signature.sign();
    }

    public boolean verify(byte[] instruction, byte[] signed) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initVerify(keys.getPublic());
        signature.update(instruction);
        return signature.verify(signed);
    }
}
