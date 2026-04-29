namespace SimpleMath;

public interface IRepository<T>
{
    T? GetById(int id);
    bool Save(T entity);
    bool Delete(int id);
}

public class User
{
    public int Id { get; set; }
    public string Name { get; set; } = string.Empty;
    public string Email { get; set; } = string.Empty;
    public bool IsActive { get; set; }
}

public class UserService
{
    private readonly IRepository<User> _repository;

    public UserService(IRepository<User> repository)
    {
        _repository = repository;
    }

    public User? GetUser(int id)
    {
        return _repository.GetById(id);
    }

    public bool CreateUser(string name, string email)
    {
        if (string.IsNullOrWhiteSpace(name))
            throw new ArgumentException("Name is required.", nameof(name));
        if (string.IsNullOrWhiteSpace(email) || !email.Contains("@"))
            throw new ArgumentException("Valid email is required.", nameof(email));

        var user = new User { Name = name, Email = email, IsActive = true };
        return _repository.Save(user);
    }

    public bool DeactivateUser(int id)
    {
        var user = _repository.GetById(id);
        if (user == null)
            return false;

        user.IsActive = false;
        return _repository.Save(user);
    }
}
