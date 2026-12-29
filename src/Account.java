import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int number;
    private final String name, salt, pinHash;
    private long balance; // stored in paise to avoid rounding errors
    private final List<String> history = new ArrayList<>();

    Account(int number, String name, String salt, String pinHash) {
        this.number = number;
        this.name = name;
        this.salt = salt;
        this.pinHash = pinHash;
    }

    public int getNumber() { return number; }
    public String getName() { return name; }
    public long getBalance() { return balance; }
    String getSalt() { return salt; }
    String getPinHash() { return pinHash; }
    List<String> getHistory() { return new ArrayList<>(history); }

    void apply(long change, String label) {
        balance += change;
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        history.add(0, String.format("%s | %s | %s%.2f | Balance %.2f",
                time, label, change < 0 ? "-" : "+", Math.abs(change) / 100.0, balance / 100.0));
    }
}
