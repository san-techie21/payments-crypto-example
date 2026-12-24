using System.Security.Cryptography;

namespace Bank.Statements;

/// <summary>The short reference older branch terminals print on a statement.</summary>
public static class BranchReference
{
    public static string For(byte[] statement) => Convert.ToHexString(SHA1.HashData(statement))[..12];
}
