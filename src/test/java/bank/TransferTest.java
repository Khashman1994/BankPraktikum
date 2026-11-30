package bank;

import bank.exceptions.TransactionAttributeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests für die Klasse Transfer.
 * Bei calculate() werden zusätzlich IncomingTransfer und OutgoingTransfer getestet.
 */
public class TransferTest {

    /** Normale Überweisung über 100 von Adam an Eva. */
    private Transfer transfer;

    /** Eingehende Überweisung über 300 (Eva an Adam), calculate() muss positiv sein. */
    private IncomingTransfer incoming;

    /** Ausgehende Überweisung über 500 (Adam an Vermieter), calculate() muss negativ sein. */
    private OutgoingTransfer outgoing;

    /**
     * Legt vor jedem Test neue Testdaten an.
     *
     * @throws TransactionAttributeException darf bei gültigen Werten nicht auftreten
     */
    @BeforeEach
    public void init() throws TransactionAttributeException {
        transfer = new Transfer("01.01.2026", 100, 
        "Essen", "Adam", "Eva");

        incoming = new IncomingTransfer("02.01.2026", 300,
         "Geschenk", "Eva", "Adam");

        outgoing = new OutgoingTransfer("03.01.2026", 500,
         "Miete", "Adam", "Vermieter");
    }

    /** Positivtest: Der Konstruktor setzt alle fünf Attribute richtig. */
    @Test
    public void testConstructor() {
        assertEquals("01.01.2026", transfer.getDate());
        assertEquals(100, transfer.getAmount());
        assertEquals("Essen", transfer.getDescription());
        assertEquals("Adam", transfer.getSender());
        assertEquals("Eva", transfer.getRecipient());
    }

        /**
     * Positivtest: Der Copy-Konstruktor erzeugt ein gleiches, aber eigenes Objekt.
     *
     * @throws TransactionAttributeException darf hier nicht auftreten
     */
    @Test
    public void testCopyConstructor() throws TransactionAttributeException {
        Transfer copy = new Transfer(transfer);
        assertEquals(transfer, copy);       // gleicher Inhalt
        assertNotSame(transfer, copy);      // aber ein anderes Objekt
    }
        /**
     * Prüft calculate() bei Transfer, IncomingTransfer und OutgoingTransfer.
     * Transfer und IncomingTransfer geben den Betrag positiv zurück,
     * OutgoingTransfer negativ (Polymorphie: jede Klasse hat ihr eigenes calculate()).
     */
    @Test
    public void testCalculate() {
        assertEquals(100, transfer.calculate());
        assertEquals(300, incoming.calculate());
        assertEquals(-500, outgoing.calculate());
    }

        /**
     * Negativtest: Ein Betrag von 0 oder kleiner wirft eine TransactionAttributeException,
     * schon beim Erzeugen des Objekts.
     *
     * @param amount der ungültige Betrag für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -100.0})
    public void testInvalidAmountThrows(double amount) {
        assertThrows(TransactionAttributeException.class,
                () -> new Transfer("01.01.2026", amount, "Ungültig", "Adam", "Eva"));
    }

        /**
     * Positivtest: Positive Beträge werfen keine Exception.
     *
     * @param amount der gültige Betrag für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.01, 100.0, 1000.0})
    public void testValidAmountDoesNotThrow(double amount) {
        assertDoesNotThrow(() -> new Transfer("01.01.2026", amount, "Gültig", "Adam", "Eva"));
    }

        /**
     * Prüft equals: gleiche Überweisungen müssen gleich sein, unterschiedliche nicht.
     *
     * @throws TransactionAttributeException darf hier nicht auftreten
     */
    @Test
    public void testEquals() throws TransactionAttributeException {
        assertEquals(transfer, transfer);                                                         // 1. dasselbe Objekt
        assertEquals(transfer, new Transfer("01.01.2026", 100, "Essen", "Adam", "Eva")); // 2. gleicher Inhalt
        assertNotEquals(transfer, new Transfer("01.01.2026", 100, "Essen", "Adam", "Khashman"));// 3. anderer Empfänger
    
        assertNotEquals(transfer, null);                                                          // 4. null
        assertNotEquals(transfer, new IncomingTransfer("01.01.2026", 100, "Essen", "Adam", "Eva")); // 5. andere Klasse
    }

        /** Prüft toString inklusive Sender und Empfänger. */
    @Test
    public void testToString() {
        assertEquals("Date: 01.01.2026, Amount: 100.0, Description: Essen, Sender: Adam, Recipient: Eva",
                transfer.toString());
    }
}