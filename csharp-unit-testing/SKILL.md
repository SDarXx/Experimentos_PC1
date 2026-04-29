---
name: csharp-unit-testing
description: >
  How to write, run, and debug unit tests for C# .NET projects using xUnit.
  Use this skill whenever the user wants to add tests to a C# project, create a test
  project, run unit tests, check code coverage, fix failing tests, or work with
  mocking and test doubles. Make sure to use this skill whenever the user mentions
  unit testing, tests, test project, xUnit, NUnit, MSTest, code coverage, dotnet test,
  mocking, Arrange-Act-Assert, or wants to verify C# code behavior, even if they
  don't explicitly say "unit test."
---

# C# Unit Testing

Complete workflow for writing, running, and debugging unit tests in C# .NET projects.

## Quick start

1. **Explore** the project to understand its structure
2. **Create** a test project (if one doesn't exist)
3. **Write** tests using the Arrange-Act-Assert pattern
4. **Run** tests and check coverage
5. **Fix** any failures

## Step 1: Understand the project

Before writing tests, understand what you're testing:

1. Find the project file (`.csproj`) to identify:
   - Target framework (e.g., `net8.0`, `net9.0`)
   - Existing dependencies and NuGet packages
   - Project type (library, console app, web API)

2. Read the source files you need to test. Focus on:
   - Public classes and methods
   - Dependencies that may need mocking
   - Edge cases in the logic

```bash
# Find all .csproj files
find . -name "*.csproj"

# Read the main project file
cat <path-to-project>.csproj
```

## Step 2: Create the test project

If no test project exists, create one:

```bash
# Create xUnit test project matching the target framework
dotnet new xunit -n <ProjectName>.Tests --framework net8.0

# Add reference to the project being tested
dotnet add <ProjectName>.Tests/<ProjectName>.Tests.csproj reference <ProjectName>/<ProjectName>.csproj

# Install Moq for mocking (if the project has dependencies)
dotnet add <ProjectName>.Tests/<ProjectName>.Tests.csproj package Moq

# Install coverlet for code coverage
dotnet add <ProjectName>.Tests/<ProjectName>.Tests.csproj package coverlet.collector
```

**Framework versions:** Match the test project framework to the main project. Check the main `.csproj` for `<TargetFramework>`.

## Step 3: Write tests

### File naming

Name test files after the class they test: `CalculatorTests.cs`, `UserServiceTests.cs`.
Place them in a `Tests/` folder mirroring the source structure.

### Test structure (Arrange-Act-Assert)

Every test should follow this pattern:

```csharp
[Fact]
public void Add_TwoPositiveNumbers_ReturnsSum()
{
    // Arrange
    var calculator = new Calculator();
    var a = 5;
    var b = 3;

    // Act
    var result = calculator.Add(a, b);

    // Assert
    Assert.Equal(8, result);
}
```

### Naming convention

Use: `MethodName_Scenario_ExpectedBehavior`

Examples:
- `Divide_ByZero_ThrowsArgumentException`
- `GetUser_NonExistentId_ReturnsNull`
- `CalculateDiscount_PremiumCustomer_Returns20Percent`

### Testing exceptions

```csharp
[Fact]
public void Divide_ByZero_ThrowsArgumentException()
{
    var calculator = new Calculator();

    var exception = Assert.Throws<ArgumentException>(() => calculator.Divide(10, 0));
    Assert.Contains("cannot be zero", exception.Message);
}
```

### Theory tests (parameterized)

Use `[Theory]` with `[InlineData]` for testing multiple inputs:

```csharp
[Theory]
[InlineData(2, 3, 5)]
[InlineData(-1, 1, 0)]
[InlineData(0, 0, 0)]
public void Add_ValidInputs_ReturnsCorrectSum(int a, int b, int expected)
{
    var calculator = new Calculator();
    Assert.Equal(expected, calculator.Add(a, b));
}
```

### Mocking dependencies

When the class under test depends on interfaces, use Moq:

```csharp
[Fact]
public void ProcessOrder_ValidOrder_ReturnsSuccess()
{
    // Arrange
    var mockRepo = new Mock<IOrderRepository>();
    mockRepo.Setup(r => r.GetById(It.IsAny<int>())).Returns(new Order { Id = 1, Total = 100 });

    var service = new OrderService(mockRepo.Object);

    // Act
    var result = service.ProcessOrder(1);

    // Assert
    Assert.True(result.IsSuccess);
    mockRepo.Verify(r => r.Save(It.IsAny<Order>()), Times.Once);
}
```

### Async tests

For async methods, use `async Task` return type:

```csharp
[Fact]
public async Task GetUserAsync_ValidId_ReturnsUser()
{
    var mockRepo = new Mock<IUserRepository>();
    mockRepo.Setup(r => r.GetByIdAsync(1)).ReturnsAsync(new User { Id = 1, Name = "Alice" });

    var service = new UserService(mockRepo.Object);

    var result = await service.GetUserAsync(1);

    Assert.NotNull(result);
    Assert.Equal("Alice", result.Name);
}
```

## Step 4: Run tests

```bash
# Run all tests
dotnet test

# Run with verbose output
dotnet test --verbosity normal

# Run specific test by fully qualified name
dotnet test --filter "FullyQualifiedName~CalculatorTests.Add"

# Run tests in a specific class
dotnet test --filter "FullyQualifiedName~CalculatorTests"
```

## Step 5: Code coverage

```bash
# Run tests with coverage (requires coverlet.collector package)
dotnet test --collect:"XPlat Code Coverage"

# Generate coverage report (requires dotnet-reportgenerator-globaltool)
dotnet tool install --global dotnet-reportgenerator-globaltool
reportgenerator -reports:"**/coverage.cobertura.xml" -targetdir:"CoverageReport" -reporttypes:Html
```

## Step 6: Fix failing tests

When tests fail:

1. **Read the error message** — it usually tells you exactly what went wrong
2. **Check the assertion** — verify the expected value is correct
3. **Check the setup** — mocks may not be configured correctly
4. **Check for state issues** — tests should be independent; static state or shared resources can cause flaky tests
5. **Run the failing test in isolation** to confirm it's not an ordering issue:
   ```bash
   dotnet test --filter "FullyQualifiedName~FailingTestMethodName"
   ```

## Best practices

- **One assertion concept per test** — a test should verify one behavior. Multiple assertions are OK if they check the same concept (e.g., checking multiple properties of a returned object).
- **No test dependencies** — tests must pass regardless of execution order.
- **Descriptive names** — the test name should explain what is being tested and what the expected outcome is.
- **Test edge cases** — null inputs, empty collections, boundary values, error conditions.
- **Keep tests fast** — avoid real I/O, databases, or network calls. Use mocks or in-memory substitutes.

## Common pitfalls

| Problem | Solution |
|---------|----------|
| Test passes locally but fails in CI | Check for static state, file system dependencies, or race conditions |
| Mock not being called | Verify the method signature matches exactly (including async) |
| Coverage shows 0% | Ensure coverlet.collector is referenced and `--collect` flag is used |
| "No test is available" | Check that test project references xUnit and test classes are public |
