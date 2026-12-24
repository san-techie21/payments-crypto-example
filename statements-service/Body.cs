namespace Bank.Statements;

internal static class Body
{
    private const int MaxBytes = 64 * 1024;

    public static async Task<byte[]> ReadAsync(HttpRequest request)
    {
        var buffer = new byte[MaxBytes];
        var read = await request.Body.ReadAtLeastAsync(buffer, MaxBytes, throwOnEndOfStream: false);
        return buffer[..read];
    }
}
