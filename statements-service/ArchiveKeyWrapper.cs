using System.Security.Cryptography;

namespace Bank.Statements;

/// <summary>Wraps the key of a statement archive. Statements are kept for ten years.</summary>
public sealed class ArchiveKeyWrapper : IDisposable
{
    private readonly RSA _key = RSA.Create(3072);

    public byte[] Wrap(byte[] archiveKey) => _key.Encrypt(archiveKey, RSAEncryptionPadding.OaepSHA256);

    public void Dispose() => _key.Dispose();
}
