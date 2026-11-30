package bank;

import bank.exceptions.TransactionAttributeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests für die Klasse Payment.
 * Getestet werden: Konstruktor, Copy-Konstruktor, calculate() (Einzahlung und Auszahlung),
 * die Prüfung der Zinsen, equals und toString.
 */

public  class PaymentTest {
 
    /** Einzahlung über 1000 mit 5 % Einzahlungszins und 10 % Auszahlungszins. */
    private Payment deposit;

    /** Auszahlung über -500 mit denselben Zinsen. */
    private Payment withdrawal;

    
    /**
     * Legt vor jedem Test neue Testdaten an.
     * Eine Einzahlung und eine Auszahlung, weil calculate() für beide Fälle anders rechnet.
     * Weil init() vor JEDEM Test läuft, beeinflussen sich die Tests nicht gegenseitig.
     *
     * @throws TransactionAttributeException darf bei gültigen Werten nicht auftreten
     */
    @BeforeEach
    public void init() throws TransactionAttributeException {
        deposit = new Payment("01.01.2026", 1000, "Gehalt", 0.05, 0.1);
        withdrawal = new Payment("02.01.2026", -500, "Geldautomat", 0.05, 0.1);
    }

    /** Prüft, ob der Konstruktor alle Attribute richtig setzt. */
    @Test
    public void testConstructor() {
        assertEquals("01.01.2026", deposit.getDate());
        assertEquals(1000, deposit.getAmount());
        assertEquals("Gehalt", deposit.getDescription());
        assertEquals(0.05, deposit.getIncomingInterest());
        assertEquals(0.1, deposit.getOutgoingInterest());
    }
    /**
     * Prüft die Berechnung des eingehenden Zinses.
     
    @Test
    public void testCalculateIncomingInterest() {
        System.out.println("Einzahlung berechnet: " + deposit.calculate());
        assertEquals(50.0, deposit.calculate(), 0.1);
    }
        */


        /**
     * Positivtest: Der Copy-Konstruktor erzeugt ein gleiches, aber eigenes Objekt.
     *
     * @throws TransactionAttributeException darf hier nicht auftreten
     */
    @Test
    public void testCopyConstructor() throws TransactionAttributeException {
        Payment copy = new Payment(deposit);
        assertEquals(deposit, copy);       // gleicher Inhalt (equals)
        assertNotSame(deposit, copy);      // aber ein anderes Objekt im Speicher
    }

    /** Einzahlung (amount > 0): incomingInterest wird abgezogen. */
    @Test
    public void testCalculateIncomingInterest() {
        assertEquals(950.0, deposit.calculate(), 0.1);
    }

    /** Auszahlung (amount < 0): outgoingInterest wird aufgeschlagen. */
    @Test
    public void testCalculateOutgoingInterest() {
        assertEquals(-550.0, withdrawal.calculate(), 0.1);
    }

        /**
     * Parametrisierter Test: calculate() bei einer Einzahlung mit verschiedenen Zinssätzen.
     * Der Test läuft einmal für jeden Wert aus @ValueSource, auch für die Grenzwerte 0.0 und 1.0.
     *
     * @param interest der Einzahlungszins für diesen Durchlauf
     * @throws TransactionAttributeException darf bei gültigen Werten nicht auftreten
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.1, 0.25, 0.5, 1.0})
    public void testCalculateWithDifferentIncomingInterest(double interest) throws TransactionAttributeException {
        deposit.setIncomingInterest(interest);// Zinssatz für diesen Durchlauf setzen
        assertEquals(1000 - (1000 * interest), deposit.calculate(), 0.0001);// 0.0001 = erlaubte Abweichung bei double
    }


        /**
     * Negativtest: Zinsen außerhalb von 0 bis 1 werfen eine TransactionAttributeException.
     *
     * @param interest der ungültige Zinssatz für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.5, -0.01, 1.01, 2.0})
    public void testInvalidInterestThrows(double interest) {
        // der Code im Lambda () -> ... MUSS diese Exception werfen
        assertThrows(TransactionAttributeException.class, () -> deposit.setIncomingInterest(interest));
    }

        /**
     * Positivtest: Gültige Zinsen, auch die Grenzwerte 0 und 1, werfen keine Exception.
     *
     * @param interest der gültige Zinssatz für diesen Durchlauf
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.1, 0.25, 0.5, 1.0})
    public void testValidInterestDoesNotThrow(double interest) {
        // der Code im Lambda darf KEINE Exception werfen
        assertDoesNotThrow(() -> deposit.setIncomingInterest(interest));
    }
    /* liefert Exceptions, wenn die Zinsen außerhalb von 0 bis 1 liegen. 
     @ValueSource(doubles = {1.01  2.0})
    public void testValidInterestDoesNotThrow(double interest) {
        // der Code im Lambda darf KEINE Exception werfen
        assertDoesNotThrow(() -> deposit.setIncomingInterest(interest));
    }
        */
        /**
     * Prüft equals: gleiche Objekte müssen gleich sein, unterschiedliche nicht.
     *
     * @throws TransactionAttributeException darf hier nicht auftreten
     */
    @Test
    public void testEquals() throws TransactionAttributeException {
        assertEquals(deposit, deposit);                                                    // 1. dasselbe Objekt
        assertEquals(deposit, new Payment("01.01.2026", 1000, "Gehalt", 0.05, 0.1));       // 2. gleicher Inhalt
        //assertNotEquals(deposit, new Payment("01.01.2026", 1000, "Gehalt", 0.05, 0.1));   // 3. anderer Inhalt liefert Fehler, weil equals() nicht überschrieben ist
        assertNotEquals(deposit, withdrawal); 
        assertNotEquals(deposit, new Payment("01.01.2026", 1000, "Gehalt", 0.2, 0.1));     // 4. nur Zinsen anders
        assertNotEquals(deposit, null);                                                    // 5. null
        assertNotEquals(deposit, new Transfer("01.01.2026", 1000, "Gehalt", "A", "B"));    // 6. andere Klasse
    }

        /**
     * Prüft toString. Als Amount steht das Ergebnis von calculate(), nicht der Rohwert.
     */
    @Test
    public void testToString() {
        assertEquals("Date: 01.01.2026, Amount: 950.0, Description: Gehalt, "
                + "Incoming Interest: 0.05, Outgoing Interest: 0.1", deposit.toString());
    }

    /*verbessern Sie ggf. die Abdeckung durch weitere bzw. angepasste Tests) */
    /**
 * Negativtest: ungültige Zinssätze für Auszahlungen müssen eine Exception werfen.
 * Ergänzt, weil die Coverage gezeigt hat, dass der else-Zweig in
 * setOutgoingInterest nie ausgeführt wurde und Zeile war rot.
 */
@ParameterizedTest
@ValueSource(doubles = { -0.1, 1.1 })// welche Werte sind ungültig?
public void testInvalidOutgoingInterestThrows(double interest) {
    assertThrows(TransactionAttributeException.class,// welche Exception wirft setOutgoingInterest?
            () -> withdrawal.setOutgoingInterest(interest)); // welcher Setter soll getestet werden?
}
}