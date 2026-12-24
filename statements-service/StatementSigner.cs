using System.Security.Cryptography;

namespace Bank.Statements;

/// <summary>Signs the monthly statements customers download.</summary>
public sealed class StatementSigner : IDisposable
{
    private readonly ECDsa _key = ECDsa.Create(ECCurve.NamedCurves.nistP384);

    public byte[] Sign(byte[] statement) => _key.SignData(statement, HashAlgorithmName.SHA384);

    public void Dispose() => _key.Dispose();
}
