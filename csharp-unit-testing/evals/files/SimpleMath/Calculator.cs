namespace SimpleMath;

public class Calculator
{
    public int Add(int a, int b) => a + b;

    public int Subtract(int a, int b) => a - b;

    public int Multiply(int a, int b) => a * b;

    public double Divide(int a, int b)
    {
        if (b == 0)
            throw new ArgumentException("Cannot divide by zero.", nameof(b));
        return (double)a / b;
    }

    public double Average(IEnumerable<int> numbers)
    {
        if (numbers == null || !numbers.Any())
            throw new ArgumentException("Cannot calculate average of empty collection.", nameof(numbers));
        return numbers.Average();
    }
}
