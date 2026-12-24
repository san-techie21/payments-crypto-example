package bank.payments.vault;

import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

/** Reads card records archived before 2015. They are still encrypted with Triple DES. */
public final class CardArchiveReader {

    private final SecretKey archiveKey;

    public CardArchiveReader(SecretKey archiveKey) {
        this.archiveKey = archiveKey;
    }

    public byte[] read(byte[] iv, byte[] record) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, archiveKey, new IvParameterSpec(iv));
        return cipher.doFinal(record);
    }
}
