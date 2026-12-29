import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

/** Business logic and file storage. Methods are synchronized so balances stay correct. */
public class BankService implements BankOperations {
    private static final long MAX = 100_000_000_00L; // limit per transaction, in paise
    private final Path file;
    private HashMap<Integer, Account> accounts = new HashMap<>();

    @SuppressWarnings("unchecked")
    public BankService(String path) {
        file = Paths.get(path);
        if (!Files.exists(file)) return;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            accounts = (HashMap<Integer, Account>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    private void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(accounts);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save data", e);
        }
    }

    private static String hash(String salt, String pin) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest((salt + pin).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(d);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void checkAmount(long paise) {
        if (paise <= 0 || paise > MAX) throw new IllegalArgumentException("Enter a valid amount");
    }

    public synchronized Account open(String name, String pin, long initial) {
        if (name == null || !name.trim().matches("[\\p{L} .]{2,40}"))
            throw new IllegalArgumentException("Name must be 2 to 40 letters");
        if (pin == null || !pin.matches("\\d{4}"))
            throw new IllegalArgumentException("PIN must be 4 digits");
        if (initial < 0 || initial > MAX) throw new IllegalArgumentException("Enter a valid amount");
        int number = 1001 + accounts.size();
        String salt = Long.toHexString(new SecureRandom().nextLong());
        Account a = new Account(number, name.trim(), salt, hash(salt, pin));
        if (initial > 0) a.apply(initial, "Opening deposit");
        accounts.put(number, a);
        save();
        return a;
    }

    public synchronized Account find(int number) {
        Account a = accounts.get(number);
        if (a == null) throw new IllegalArgumentException("Account not found");
        return a;
    }

    public synchronized Account login(int number, String pin) {
        Account a = accounts.get(number);
        if (a == null || pin == null || !a.getPinHash().equals(hash(a.getSalt(), pin)))
            throw new IllegalArgumentException("Wrong account number or PIN");
        return a;
    }

    public synchronized void deposit(int number, long paise) {
        checkAmount(paise);
        find(number).apply(paise, "Deposit");
        save();
    }

    public synchronized void withdraw(int number, long paise) {
        checkAmount(paise);
        Account a = find(number);
        if (a.getBalance() < paise) throw new IllegalArgumentException("Insufficient balance");
        a.apply(-paise, "Withdrawal");
        save();
    }

    public synchronized void transfer(int from, int to, long paise) {
        checkAmount(paise);
        if (from == to) throw new IllegalArgumentException("Choose a different account");
        Account source = find(from), target = find(to);
        if (source.getBalance() < paise) throw new IllegalArgumentException("Insufficient balance");
        source.apply(-paise, "Transfer to " + to);
        target.apply(paise, "Transfer from " + from);
        save();
    }

    public synchronized List<String> history(int number) {
        return find(number).getHistory();
    }
}
