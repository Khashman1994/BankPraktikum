package bank;

import bank.exceptions.*;
import java.io.IOException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;





public class PrivateBank implements Bank {

    /**
    * Ordner, in dem die Konten als JSON-Dateien gespeichert werden.
    */
    private String directoryName;
    /** Der Typ List&lt;Transaction&gt;, 
     * damit Gson für jedes Element den TransactionSerializer benutzt. */
private Gson gson = new GsonBuilder()
        .registerTypeAdapter(Transaction.class, new TransactionSerializer())
        .setPrettyPrinting()
        .create();

     /** Der Typ List<Transaction>, damit Gson für jedes Element den TransactionSerializer benutzt. */
private Type transactionListType = new TypeToken<List<Transaction>>() {}.getType();

       /**
     * Name der privaten Bank.
     */
  private  String name;
  /**
     * Zinssatz bei Einzahlungen (Wert zwischen 0.0 und 1.0).
     * Wird bei Payments in addTransaction übernommen.
     */
  private  double incomingInterest;

    /**
     * Zinssatz bei Auszahlungen (Wert zwischen 0.0 und 1.0).
     * Wird bei Payments in addTransaction übernommen.
     */
  private  double outgoingInterest;
   /**
     * Verknüpft jeden Kontonamen mit seiner Liste von Transaktionen.
     * Schlüssel: Name des Kontos, Wert: Liste der zugehörigen Transaktionen.
     */
private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();
  /**
 * Speichert das angegebene Konto als JSON-Datei im Ordner directoryName.
 * Geschrieben wird mit einem FileWriter.
 *
 * @param account der Name des Kontos
 * @throws IOException wenn die Datei nicht geschrieben werden konnte
 */
private void writeAccount(String account) throws IOException {
    new File(directoryName).mkdirs();                         // Ordner anlegen, falls er fehlt
    File file = new File(directoryName, account + ".json");   // z. B. BankData/Adam.json
    try (FileWriter writer = new FileWriter(file)) {          // Ausgabestrom in die Datei
        gson.toJson(accountsToTransactions.get(account), transactionListType, writer);
    }           // hier: close() -> Puffer wird geschrieben
}


/**
 * Liest alle Konten (alle .json-Dateien) aus dem Ordner directoryName
 * und trägt sie in accountsToTransactions ein.
 * Gelesen wird mit einem FileReader.
 *
 * @throws IOException wenn eine Datei nicht gelesen werden konnte
 */
private void readAccounts() throws IOException {
    File[] files = new File(directoryName).listFiles();
    if (files == null) {
        return; // Ordner gibt es noch nicht
    }
    for (File file : files) {
        String fileName = file.getName();
        if (fileName.endsWith(".json")) {
            //Z.B. "Adam.json" -> "Adam"
            String account = fileName.substring(0, fileName.length() - ".json".length());
            try (FileReader reader = new FileReader(file)) {  // Eingabestrom aus der Datei
                List<Transaction> transactions = gson.fromJson(reader, transactionListType);
                accountsToTransactions.put(account, transactions);
              
            }
        }
    }
}
/**
 * Gibt den Ordner zurück, in dem die Konten gespeichert werden.
 *
 * @return der Ordner
 */
  public String getDirectoryName() {
        return directoryName;
    }


  /**
     * Gibt den Namen der Bank zurück.
     *
     * @return der Name der Bank
     */
  public String getName() {
    return name;
  }
  /**
     * Setzt den Namen der Bank.
     *
     * @param name der neue Name der Bank
     */
  public void setName(String name) {
    this.name = name;
  }
   /**
     * Gibt den Zinssatz für Einzahlungen zurück.
     *
     * @return der Einzahlungszinssatz
     */
  public double getIncomingInterest() {
    return incomingInterest;
  }

    /**
     * Setzt den Zinssatz für Einzahlungen mit Validierung.
     *
     * @param incomingInterest der Zinssatz als Dezimalzahl (0.0 bis 1.0)
     * @throws TransactionAttributeException wenn der Wert außerhalb von 0 bis 1 liegt
     */

  public void setIncomingInterest(double incomingInterest) throws TransactionAttributeException  {
    if (incomingInterest >= 0 && incomingInterest <= 1) {
        this.incomingInterest = incomingInterest;
    } else {
        throw new TransactionAttributeException("Incoming interest must be between 0 and 1.");
    }
}

    /**
     * Gibt den Zinssatz für Auszahlungen zurück.
     *
     * @return der Auszahlungszinssatz
     */
  public double getOutgoingInterest() {
    return outgoingInterest;
  }

  
  public void setOutgoingInterest(double outgoingInterest) throws TransactionAttributeException {
    if (outgoingInterest >= 0 && outgoingInterest <= 1) {
        this.outgoingInterest = outgoingInterest;
    } else {
        throw new TransactionAttributeException("Outgoing interest must be between 0 and 1.");
    }
}

 /**    
    * Liest danach alle gespeicherten Konten aus dem Ordner ein.
     ...
     * @param directoryName    der Ordner, in dem die Konten gespeichert werden
     ...
     * @throws IOException wenn die Konten nicht gelesen werden konnten
     */
  public PrivateBank(String name, double incomingInterest, double outgoingInterest,
     String directoryName) throws TransactionAttributeException, IOException {
    this.name = name;
    setIncomingInterest(incomingInterest);
    setOutgoingInterest(outgoingInterest);
    this.directoryName = directoryName;
     readAccounts();
  }
  

   /**
     * Copy-Konstruktor: Erzeugt eine neue Bank mit den gleichen Werten
     * für name, incomingInterest und outgoingInterest wie other.
     *
     * @param other die zu kopierende PrivateBank
 * @throws TransactionAttributeException 
     */
  public PrivateBank(PrivateBank other) throws TransactionAttributeException, IOException {
    this(other.name, other.incomingInterest, other.outgoingInterest, other.directoryName);
}

// toString method
  @Override
  public String toString() {
    return "PrivateBank{" +
            "name='" + name + '\'' +
            ", incomingInterest=" + incomingInterest +
            ", outgoingInterest=" + outgoingInterest +
            ", accountsToTransactions=" + accountsToTransactions +
            ", directoryName='" + directoryName + '\'' +
            '}';
  }
//equals method
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PrivateBank that = (PrivateBank) o;
    return Double.compare(that.incomingInterest, incomingInterest) == 0 &&
            Double.compare(that.outgoingInterest, outgoingInterest) == 0 &&
            Objects.equals(name, that.name) &&
            Objects.equals(directoryName, that.directoryName) &&
            accountsToTransactions.equals(that.accountsToTransactions);
  }


  /**
 * Legt ein neues, leeres Konto an.
 *
 * @param account der Name des Kontos
 * @throws AccountAlreadyExistsException wenn das Konto bereits existiert
   * @throws IOException wenn das Konto nicht gespeichert werden konnte
 */
@Override
public void createAccount(String account) throws AccountAlreadyExistsException, IOException {
    if (accountsToTransactions.containsKey(account)) {
        throw new AccountAlreadyExistsException("Konto " + account + " existiert bereits!");
    }
    accountsToTransactions.put(account, new ArrayList<>());
    writeAccount(account);
}

/**
 * Legt ein neues Konto mit bereits vorhandenen Transaktionen an.
 * Doppelte Transaktionen werden nicht akzeptiert.
 *
 * @param account      der Name des Kontos
 * @param transactions die Transaktionen für das neue Konto
 * @throws AccountAlreadyExistsException    wenn das Konto bereits existiert
 * @throws TransactionAlreadyExistException wenn eine Transaktion doppelt vorkommt
 * @throws TransactionAttributeException    wenn eine Transaktion ungültige Attribute hat
 *   @throws IOException wenn das Konto nicht gespeichert werden konnte
 */
@Override
public void createAccount(String account, List<Transaction> transactions)
        throws AccountAlreadyExistsException, TransactionAlreadyExistException, TransactionAttributeException , IOException {

    createAccount(account); // Methodenaufruf von oben: prüft + legt Konto an -> Redundanz beseitigt

    for (Transaction transaction : transactions) {
        try {
            addTransaction(account, transaction); // prüft Attribute, Zinsen und Duplikate, fügt hinzu
        } catch (AccountDoesNotExistException e) {
            //passiert nicht, da Konto gerade angelegt wurde
        }
    }
}



/**
 * Fügt einem bestehenden Konto eine Transaktion hinzu.
 * Bei Payments werden die Zinssätze der Bank übernommen.
 *
 * @param account     der Name des Kontos
 * @param transaction die hinzuzufügende Transaktion
 * @throws TransactionAlreadyExistException wenn die Transaktion bereits existiert
 * @throws AccountDoesNotExistException     wenn das Konto nicht existiert
 * @throws TransactionAttributeException    wenn die Transaktion ungültige Attribute hat
 */
/**
 * Fügt einem bestehenden Konto eine Transaktion hinzu.
 * Bei Payments werden die Zinssätze der Bank übernommen.
 * <p>
 * Die Attribute der Transaktion (Betrag bei Transfers, Zinsen bei Payments) werden hier
 * nicht noch einmal geprüft: Das machen bereits die Setter in {@link Payment} und
 * {@link Transfer}, die von den Konstruktoren aufgerufen werden. Ein ungültiges Objekt
 * kann deshalb gar nicht erst entstehen.
 *
 * @param account     der Name des Kontos
 * @param transaction die hinzuzufügende Transaktion
 * @throws TransactionAlreadyExistException wenn die Transaktion bereits existiert
 * @throws AccountDoesNotExistException     wenn das Konto nicht existiert
 * @throws TransactionAttributeException    wenn beim Übernehmen der Zinsen ein ungültiger Wert gesetzt würde
 * @throws IOException if there is an error reading or writing account data
 */
@Override
public void addTransaction(String account, Transaction transaction)
        throws TransactionAlreadyExistException, AccountDoesNotExistException, TransactionAttributeException, IOException {

    // 1. Existiert das Konto?
    if (!accountsToTransactions.containsKey(account)) {
        throw new AccountDoesNotExistException("Konto " + account + " existiert nicht!");
    }

    // 2. Zinsen der Bank übernehmen (verlangt die Aufgabe).
    //    HINWEIS: Betrag und Zinsen werden hier NICHT mehr geprüft.
    //    Die Prüfung steht in den Settern:
    //      - Transfer.setAmount()            -> Betrag muss > 0 sein
    //      - Payment.setIncomingInterest()   -> Zins zwischen 0 und 1
    //      - Payment.setOutgoingInterest()   -> Zins zwischen 0 und 1
    //    Die Konstruktoren rufen diese Setter auf, also scheitert ein ungültiges
    //    Objekt schon beim "new" und kommt nie bis hierher.
    if (transaction instanceof Payment) {
        Payment payment = (Payment) transaction;
        payment.setIncomingInterest(incomingInterest);   // läuft auch durch die Prüfung im Setter
        payment.setOutgoingInterest(outgoingInterest);
    }

    // 3. Duplikat prüfen (erst NACH dem Setzen der Zinsen, weil Payment.equals die Zinsen mit vergleicht)
    List<Transaction> list = accountsToTransactions.get(account);
    if (list.contains(transaction)) {
        throw new TransactionAlreadyExistException("Transaktion existiert bereits: " + transaction);
    }

    // 4. Hinzufügen
    list.add(transaction);
    writeAccount(account);
}
/**vorher:
 * @Override
public void addTransaction(String account, Transaction transaction)
        throws TransactionAlreadyExistException, AccountDoesNotExistException, TransactionAttributeException {
    if (!accountsToTransactions.containsKey(account)) {
        throw new AccountDoesNotExistException("Konto " + account + " existiert nicht!");
    }
    // Prüfung der Attribute
    if (transaction instanceof Transfer) {
        if (transaction.getAmount() <= 0) {
            throw new TransactionAttributeException("Überweisungsbetrag muss positiv sein!");
        }
    } else if (transaction instanceof Payment) {
        Payment payment = (Payment) transaction;
        if (payment.getIncomingInterest() < 0 || payment.getIncomingInterest() > 1
                || payment.getOutgoingInterest() < 0 || payment.getOutgoingInterest() > 1) {
            throw new TransactionAttributeException("Zinsen müssen zwischen 0 und 1 liegen!");
        }
        // Zinsen der Bank übernehmen
        payment.setIncomingInterest(incomingInterest);
        payment.setOutgoingInterest(outgoingInterest);
    }
    // Duplikat-Prüfung
    List<Transaction> list = accountsToTransactions.get(account);
    if (list.contains(transaction)) {
        throw new TransactionAlreadyExistException("Transaktion existiert bereits: " + transaction);
    }
    list.add(transaction);
}

 */


/**
 * Entfernt eine Transaktion aus einem Konto.
 *
 * @param account     der Name des Kontos
 * @param transaction die zu entfernende Transaktion
 * @throws AccountDoesNotExistException     wenn das Konto nicht existiert
 * @throws TransactionDoesNotExistException wenn die Transaktion nicht gefunden wird
 * @throws IOException if there is an error reading or writing account data
 */
@Override
public void removeTransaction(String account, Transaction transaction)
        throws AccountDoesNotExistException, TransactionDoesNotExistException, IOException {
    if (!accountsToTransactions.containsKey(account)) {
        throw new AccountDoesNotExistException("Konto " + account + " existiert nicht!");
    }
    if (!accountsToTransactions.get(account).remove(transaction)) {
        throw new TransactionDoesNotExistException("Transaktion existiert nicht: " + transaction);
    }
    writeAccount(account);
}

/**
 * Prüft, ob eine Transaktion in einem Konto existiert.
 *
 * @param account     der Name des Kontos
 * @param transaction die gesuchte Transaktion
 * @return true, wenn die Transaktion existiert, sonst false
 */
@Override
public boolean containsTransaction(String account, Transaction transaction) {
    List<Transaction> list = accountsToTransactions.get(account);
    return list != null && list.contains(transaction);
}


/**
 * Gibt alle Transaktionen eines Kontos zurück.
 *
 * @param account der Name des Kontos
 * @return die Liste der Transaktionen (leer, wenn das Konto nicht existiert)
 */
@Override
public List<Transaction> getTransactions(String account) {
    return accountsToTransactions.getOrDefault(account, new ArrayList<>());
}

/**
 * Berechnet den aktuellen Kontostand als Summe aller berechneten Transaktionsbeträge.
 *
 * @param account der Name des Kontos
 * @return der aktuelle Kontostand
 */
@Override
public double getAccountBalance(String account) {
    double balance = 0;
    for (Transaction transaction : getTransactions(account)) {
        balance += transaction.calculate();
    }
    return balance;
}


/**
 * Gibt die Transaktionen eines Kontos sortiert nach berechnetem Betrag zurück.
 *
 * @param account der Name des Kontos
 * @param asc     true für aufsteigend, false für absteigend
 * @return eine neue, sortierte Liste der Transaktionen
 */
@Override
public List<Transaction> getTransactionsSorted(String account, boolean asc) {
    List<Transaction> sorted = new ArrayList<>(getTransactions(account));
    if (asc) {
        sorted.sort((a, b) -> Double.compare(a.calculate(), b.calculate()));
    } else {
        sorted.sort((a, b) -> Double.compare(b.calculate(), a.calculate()));
    }
    return sorted;
}



/**
 * Gibt nur die positiven oder nur die negativen Transaktionen eines Kontos zurück.
 *
 * @param account  der Name des Kontos
 * @param positive true für positive, false für negative Transaktionen
 * @return eine Liste der passenden Transaktionen
 */
@Override
public List<Transaction> getTransactionsByType(String account, boolean positive) {
    List<Transaction> result = new ArrayList<>();
    for (Transaction transaction : getTransactions(account)) {
        if (positive && transaction.calculate() > 0) {
            result.add(transaction);
        } else if (!positive && transaction.calculate() < 0) {
            result.add(transaction);
        }
    }
    return result;
}
 

}
