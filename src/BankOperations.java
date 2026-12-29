import java.util.List;

/** Interface: everything the bank can do. */
public interface BankOperations {
    Account open(String name, String pin, long initialPaise);
    Account login(int number, String pin);
    Account find(int number);
    void deposit(int number, long paise);
    void withdraw(int number, long paise);
    void transfer(int from, int to, long paise);
    List<String> history(int number);
}
