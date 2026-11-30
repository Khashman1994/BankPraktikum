package bank;

import bank.exceptions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests für die Klasse PrivateBank: Konstruktor, alle Methoden aus Bank,
 * die Persistierung, equals und toString.
 */
public class PrivateBankTest {

    /** Eigener Ordner nur für die Tests, damit die echten Daten in BankData nicht gelöscht werden. */
    private static final String DIRECTORY = "test-accounts";

    /** Die Bank, die getestet wird. */
    private PrivateBank bank;

    /** Einzahlung von Adam. Die Zinsen 0 werden von der Bank auf 0.05 und 0.1 gesetzt. */
    private Payment payment;

    /** Eingehende Überweisung an Adam. */
    private IncomingTransfer incoming;

    /** Ausgehende Überweisung von Adam. */
    private OutgoingTransfer outgoing;

    /**
     * Legt vor jedem Test eine Bank mit dem Konto "Adam" und drei Transaktionen an.
     * Kontostand von Adam: 950 + 300 - 500 = 750.
     *
     * @throws Exception darf bei gültigen Werten nicht auftreten
     */
    @BeforeEach
    public void init() throws Exception {
        bank = new PrivateBank("Sparkasse", 0.05, 0.1, DIRECTORY);
        payment = new Payment("01.01.2026", 1000, "Gehalt", 0, 0);
        incoming = new IncomingTransfer("02.01.2026", 300, "Geschenk", "Eva", "Adam");
        outgoing = new OutgoingTransfer("03.01.2026", 500, "Miete", "Adam", "Vermieter");

        bank.createAccount("Adam");
        bank.addTransaction("Adam", payment);
        bank.addTransaction("Adam", incoming);
        bank.addTransaction("Adam", outgoing);
    }

    /**
     * Löscht nach jedem Test alle Dateien 
     * im Testordner und den Ordner selbst,
     * damit der nächste Test wieder mit einem 
     * leeren Ordner beginnt.
     */
    @AfterEach
    public void tearDown() {
        File[] files = new File(DIRECTORY).listFiles();
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
        new File(DIRECTORY).delete();
    }

    /** Positivtest: Der Konstruktor setzt alle Attribute. */
    @Test
    public void testConstructor() {
        assertEquals("Sparkasse", bank.getName());
        assertEquals(0.05, bank.getIncomingInterest());
        assertEquals(0.1, bank.getOutgoingInterest());
        assertEquals(DIRECTORY, bank.getDirectoryName());
    }

        /**
     * Negativtest: Ungültige Zinsen im Konstruktor werfen eine TransactionAttributeException.
     *
     * @param interest der ungültige Zinssatz für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 1.1})
    public void testConstructorWithInvalidInterest(double interest) {
        // ungültiger Einzahlungszins
        assertThrows(TransactionAttributeException.class,
                () -> new PrivateBank("Test", interest, 0.1, DIRECTORY));
        // ungültiger Auszahlungszins
        assertThrows(TransactionAttributeException.class,
                () -> new PrivateBank("Test", 0.05, interest, DIRECTORY));
    }

        /**
     * Prüft die Persistierung: Eine neue Bank auf demselben Ordner liest 
     * die gespeicherten Konten ein und ist danach gleich 
     *  der ursprünglichen Bank.Damit werden writeAccount,
     *  readAccounts und der TransactionSerializer gemeinsam getestet.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testReadAccountsFromFiles() throws Exception {
        // liest test-accounts/Adam.json
        PrivateBank loaded = new PrivateBank("Sparkasse", 0.05, 0.1, DIRECTORY);
        // Speicher == Datei
        assertEquals(bank, loaded); 
        // Kontostand aus der Datei
        assertEquals(750.0, loaded.getAccountBalance("Adam"));    
        // CLASSNAME hat funktioniert. get(2) ist das dritte Element, weil Listen bei 0 beginnen.             
        assertInstanceOf(OutgoingTransfer.class, loaded.getTransactions("Adam").get(2));   
    }

        /**
     * Positivtest: Neue Konten werden angelegt und als Datei gespeichert.
     *
     * @param account der Name des neuen Kontos für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(strings = {"Eva", "Tom", "Konto Lisa"})
    public void testCreateAccount(String account) {
        assertDoesNotThrow(() -> bank.createAccount(account));                      // klappt ohne Exception
        assertTrue(bank.getTransactions(account).isEmpty());                         // Konto ist leer
        assertTrue(new File(DIRECTORY, account + ".json").exists());                 // Datei wurde gespeichert
    }

    /** Negativtest: Ein Konto, das es schon gibt, 
     * darf nicht nochmal angelegt werden. */
    @Test
    public void testCreateAccountAlreadyExists() {
        assertThrows(AccountAlreadyExistsException.class, () -> bank.createAccount("Adam"));
    }

        /**
     * Positivtest: Konto mit einer Liste anlegen. Payment-Zinsen werden von der Bank übernommen,
     * weil createAccount(String, List) intern addTransaction aufruft.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testCreateAccountWithList() throws Exception {
        List<Transaction> list = List.of(
                new Payment("01.02.2026", 100, "Start", 0, 0),
                new IncomingTransfer("02.02.2026", 50, "Taschengeld", "Adam", "Eva"));

        bank.createAccount("Eva", list);

        assertEquals(145.0, bank.getAccountBalance("Eva"), 0.01);               // Zinsen wurden angewendet
        assertTrue(new File(DIRECTORY, "Eva.json").exists());                     // Datei wurde gespeichert
    }

    /**
     * Negativtest: Zwei gleiche Transaktionen in der Liste werfen eine Exception.
     *
     * @throws Exception darf beim Erzeugen der Payments nicht auftreten
     */
    @Test
    public void testCreateAccountWithDuplicates() throws Exception {
        List<Transaction> list = List.of(
                new Payment("01.02.2026", 100, "Start", 0, 0),
                new Payment("01.02.2026", 100, "Start", 0, 0));     // genau gleich

       assertThrows(TransactionAlreadyExistException.class, () -> bank.createAccount("Eva", list));
    }

        /**
     * Positivtest: Eine neue Transaktion wird hinzugefügt und auch in der Datei gespeichert.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testAddTransaction() throws Exception {
        Payment newPayment = new Payment("04.01.2026", -100, "Einkauf", 0, 0);
        bank.addTransaction("Adam", newPayment);

        assertTrue(bank.containsTransaction("Adam", newPayment));                       // im Speicher
        PrivateBank loaded = new PrivateBank("Sparkasse", 0.05, 0.1, DIRECTORY);
        assertTrue(loaded.containsTransaction("Adam", newPayment));                     // auch in der Datei
    }

    /** Negativtest: Hinzufügen zu einem Konto, das es nicht gibt. */
    @Test
    public void testAddTransactionAccountDoesNotExist() {
        assertThrows(AccountDoesNotExistException.class, () -> bank.addTransaction("Unbekannt", payment));
    }

    /** Negativtest: Eine Transaktion, die schon im Konto ist, darf nicht nochmal hinzugefügt werden. */
    @Test
    public void testAddTransactionAlreadyExists() {
        assertThrows(TransactionAlreadyExistException.class, () -> bank.addTransaction("Adam", payment));
    }

    /**
     * Negativtest: Eine Überweisung mit ungültigem Betrag kommt gar nicht bis zur Bank,
     * weil schon das new die Exception wirft. Das Konto bleibt unverändert.
     *
     * @param amount der ungültige Betrag für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -500})
    public void testAddTransactionWithInvalidAmount(double amount) {
        assertThrows(TransactionAttributeException.class, () -> bank.addTransaction("Adam",
                new OutgoingTransfer("05.01.2026", amount, "Ungültig", "Adam", "Eva")));
        assertEquals(3, bank.getTransactions("Adam").size());                          // immer noch 3
    }

        /**
     * Positivtest: Eine Transaktion wird entfernt, auch aus der Datei.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testRemoveTransaction() throws Exception {
        bank.removeTransaction("Adam", outgoing);

        assertFalse(bank.containsTransaction("Adam", outgoing)); // im Speicher weg
        PrivateBank loaded = new PrivateBank("Sparkasse", 0.05, 0.1, DIRECTORY);
        assertFalse(loaded.containsTransaction("Adam", outgoing));// in der Datei weg
        assertEquals(2, loaded.getTransactions("Adam").size());// noch so viele übrig
    }

    /** Negativtest: Entfernen aus einem Konto, das es nicht gibt. */
    @Test
    public void testRemoveTransactionAccountDoesNotExist() {
        assertThrows(AccountDoesNotExistException.class, () -> bank.removeTransaction("Unbekannt", payment));
    }

    /**
     * Negativtest: Eine Transaktion, die nicht im Konto ist, kann nicht entfernt werden.
     *
     * @throws Exception darf beim Erzeugen des Payments nicht auftreten
     */
    @Test
    public void testRemoveTransactionDoesNotExist() throws Exception {
        Payment unknown = new Payment("09.09.2026", 1, "Gibt es nicht", 0, 0);
        assertThrows(TransactionDoesNotExistException.class, () -> bank.removeTransaction("Adam", unknown));
    }

        /** Prüft containsTransaction: vorhanden, nicht vorhanden und unbekanntes Konto. */
    @Test
    public void testContainsTransaction() throws Exception {
        assertTrue(bank.containsTransaction("Adam", payment));                                            // ist drin
        assertFalse(bank.containsTransaction("Adam", new Payment("09.09.2026", 1, "X", 0, 0)));           // ist nicht drin
        assertFalse(bank.containsTransaction("Unbekannt", payment));                                      // Konto gibt es nicht
    }

    /** Prüft getTransactions: alle Transaktionen in Reihenfolge, bei unbekanntem Konto eine leere Liste. */
    @Test
    public void testGetTransactions() {
        assertEquals(List.of(payment, incoming, outgoing), bank.getTransactions("Adam"));
        assertTrue(bank.getTransactions("Unbekannt").isEmpty());                                           // leer, nicht null
    }

    /** Prüft getAccountBalance: 950 + 300 - 500 = 750, ein unbekanntes Konto hat 0. */
    @Test
    public void testGetAccountBalance() {
        assertEquals(750.0, bank.getAccountBalance("Adam"), 0.01);
        assertEquals(0.0, bank.getAccountBalance("Unbekannt"), 0.01);
    }

        /**
     * Prüft getTransactionsSorted: aufsteigend und absteigend nach calculate().
     * calculate()-Werte: payment 950, incoming 300, outgoing -500.
     *
     * @param asc true = aufsteigend, false = absteigend
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void testGetTransactionsSorted(boolean asc) {
        List<Transaction> sorted = bank.getTransactionsSorted("Adam", asc);
        if (asc) {
            assertEquals(List.of(outgoing, incoming, payment), sorted);// klein → groß
        } else {
            assertEquals(List.of(payment, incoming, outgoing), sorted);// groß → klein: 950, 300, -500
        }
    }

    /**
     * Prüft getTransactionsByType: nur positive oder nur negative Transaktionen.
     *
     * @param positive true = nur positive, false = nur negative
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void testGetTransactionsByType(boolean positive) {
        List<Transaction> result = bank.getTransactionsByType("Adam", positive);
        if (positive) {
            assertEquals(List.of(payment, incoming), result);// 950 und 300
        } else {
            assertEquals(List.of(outgoing), result); // nur die negative
        }
    }

        /**
     * Positivtest: Der Copy-Konstruktor erzeugt eine gleiche, aber eigene Bank.
     * Die Kopie liest denselben Ordner und hat deshalb dieselben Konten.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testCopyConstructor() throws Exception {
        PrivateBank copy = new PrivateBank(bank);
        assertEquals(bank, copy);
        assertNotSame(bank, copy);
    }

    /**
     * Prüft equals: gleiche Bank, andere Bank, null, andere Klasse
     * und eine Bank, die danach ein Konto mehr hat.
     *
     * @throws Exception darf hier nicht auftreten
     */
    @Test
    public void testEquals() throws Exception {
        PrivateBank same = new PrivateBank("Sparkasse", 0.05, 0.1, DIRECTORY);
        assertEquals(bank, same); // gleiche Werte, gleiche Konten
        assertNotEquals(bank, new PrivateBank("Commerzbank", 0.05, 0.1, DIRECTORY));      // anderer Name
        assertNotEquals(bank, null);  // null
        assertNotEquals(bank, "Sparkasse");// andere Klasse

        same.createAccount("Eva"); // same bekommt ein Konto mehr
        assertNotEquals(bank, same); // jetzt nicht mehr gleich
    }

    /** Prüft toString: Der Text beginnt mit dem Namen und den Zinsen und enthält das Konto Adam. */
    @Test
    public void testToString() {
        String text = bank.toString();
        assertTrue(text.startsWith("PrivateBank{name='Sparkasse', incomingInterest=0.05, outgoingInterest=0.1"));
        assertTrue(text.contains("Adam"));
    }
}