using Bank.Statements;

var builder = WebApplication.CreateBuilder(args);
builder.Services.AddSingleton<StatementSigner>();
builder.Services.AddSingleton<ArchiveKeyWrapper>();

var app = builder.Build();

app.MapPost("/statements/sign", async (HttpRequest request, StatementSigner signer) =>
    Results.Bytes(signer.Sign(await Body.ReadAsync(request))));
app.MapPost("/statements/reference", async (HttpRequest request) =>
    Results.Text(BranchReference.For(await Body.ReadAsync(request))));
app.MapPost("/statements/archive-key", async (HttpRequest request, ArchiveKeyWrapper wrapper) =>
    Results.Bytes(wrapper.Wrap(await Body.ReadAsync(request))));

app.Run();
