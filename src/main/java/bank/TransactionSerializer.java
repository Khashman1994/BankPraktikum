package bank;
import com.google.gson.*;
import bank.exceptions.TransactionAttributeException;
import java.lang.reflect.Type;
/**
 * Serializer und Deserializer für Transaktionen.
 * Wandelt Transaktionen in JSON um und wieder zurück.
 * Mit CLASSNAME wird gespeichert, welche Klasse die Transaktion hat,
 * damit beim Einlesen das richtige Objekt erzeugt wird.
 */

// Objekt → JSON

/**
 * Wandelt eine Transaktion in ein JSON-Objekt mit CLASSNAME und INSTANCE um.
 *
 * @param transaction die Transaktion, die gespeichert werden soll
 * @param type        der Typ des Objekts (wird nicht benutzt)
 * @param context     der Gson-Kontext (wird nicht benutzt)
 * @return das JSON-Objekt der Transaktion
 */
public class TransactionSerializer implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {

    @Override
    public JsonElement serialize(Transaction transaction, Type type, JsonSerializationContext context) {

        // 1. Das innere Objekt "INSTANCE" bauen
        JsonObject instance = new JsonObject();

        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;
            //payment.getIncomingInterest(): Getter aus Payment
            instance.addProperty("incomingInterest", payment.getIncomingInterest());
            instance.addProperty("outgoingInterest", payment.getOutgoingInterest());
        } else if (transaction instanceof Transfer) {
            Transfer transfer = (Transfer) transaction;
            //transfer.getSender(): Getter aus Transfer
            instance.addProperty("sender", transfer.getSender());
            instance.addProperty("recipient", transfer.getRecipient());
        }
        // Diese drei haben ALLE Transaktionen:
        instance.addProperty("date", transaction.getDate());
        instance.addProperty("amount", transaction.getAmount());
        instance.addProperty("description", transaction.getDescription());

        // 2. Das äußere Objekt mit CLASSNAME und INSTANCE bauen
        JsonObject result = new JsonObject();
        result.addProperty("CLASSNAME", transaction.getClass().getSimpleName());
        result.add("INSTANCE", instance);

        return result;
    }
// JSON → Objekt

/**
 * Erzeugt aus einem JSON-Objekt wieder eine Transaktion.
 * Je nach CLASSNAME wird ein Payment, IncomingTransfer oder OutgoingTransfer erzeugt.
 *
 * @param json    das JSON-Objekt mit CLASSNAME und INSTANCE
 * @param type    der Zieltyp (wird nicht benutzt)
 * @param context der Gson-Kontext (wird nicht benutzt)
 * @return die erzeugte Transaktion
 * @throws JsonParseException wenn der CLASSNAME unbekannt ist oder ein Wert ungültig ist
 */
    @Override
public Transaction deserialize(JsonElement json, Type type, JsonDeserializationContext context)
        throws JsonParseException {

    // 1. Äußeres Objekt lesen
    JsonObject object = json.getAsJsonObject();
    String className = object.get("CLASSNAME").getAsString();
    JsonObject instance = object.get("INSTANCE").getAsJsonObject();

    // 2. Die drei gemeinsamen Attribute lesen
    String date = instance.get("date").getAsString();
    double amount = instance.get("amount").getAsDouble();
    String description = instance.get("description").getAsString();

    // 3. Je nach CLASSNAME das passende Objekt erzeugen
    try {
        if (className.equals("Payment")) {
            double incomingInterest = instance.get("incomingInterest").getAsDouble();
            double outgoingInterest = instance.get("outgoingInterest").getAsDouble();
            return new Payment(date, amount, description, incomingInterest, outgoingInterest);
        }
        String sender = instance.get("sender").getAsString();
        String recipient = instance.get("recipient").getAsString();
        if (className.equals("IncomingTransfer")) {
            return new IncomingTransfer(date, amount, description, sender, recipient);
        }
        if (className.equals("OutgoingTransfer")) {
            return new OutgoingTransfer(date, amount, description, sender, recipient);
        }
        throw new JsonParseException("Unbekannter Typ: " + className);

    }      catch (TransactionAttributeException e) {
        throw new JsonParseException("Ungültige Transaktion: " + e.getMessage(), e);
    }
}

}