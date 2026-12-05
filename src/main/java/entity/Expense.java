package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One shared cost in a group. People are identified by email, like in Group.
 */
public class Expense {
    private final String id;
    private final String groupId;
    private final String description;
    private final String payerEmail;
    private final List<String> participantEmails;
    private final BigDecimal amount;
    private final String currency;
    private final LocalDate date;
    private final SplitStrategy splitStrategy;
    // What the user typed, before converting to the group's currency
    // (same as amount and currency when no conversion was needed)
    private final BigDecimal originalAmount;
    private final String originalCurrency;
    private final BigDecimal exchangeRate;

    /** An expense entered in the group's own currency (no conversion, rate 1). */
    public Expense(String id, String groupId, String description, String payerEmail,
                   List<String> participantEmails, BigDecimal amount, String currency,
                   LocalDate date, SplitStrategy splitStrategy) {
        this(id, groupId, description, payerEmail, participantEmails, amount, currency, date, splitStrategy,
                amount, currency, BigDecimal.ONE);
    }

    /** An expense entered in another currency and converted to the group's currency. */
    public Expense(String id, String groupId, String description, String payerEmail,
                   List<String> participantEmails, BigDecimal amount, String currency,
                   LocalDate date, SplitStrategy splitStrategy,
                   BigDecimal originalAmount, String originalCurrency, BigDecimal exchangeRate) {
        // Business rules: an expense can never be created without these
        if (description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (participantEmails.isEmpty()) {
            throw new IllegalArgumentException("An expense needs at least one participant.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (originalAmount == null || originalAmount.signum() <= 0) {
            throw new IllegalArgumentException("Original amount must be greater than zero.");
        }
        if (originalCurrency == null || originalCurrency.isBlank()) {
            throw new IllegalArgumentException("Original currency cannot be empty.");
        }
        if (exchangeRate == null || exchangeRate.signum() <= 0) {
            throw new IllegalArgumentException("Exchange rate must be greater than zero.");
        }
        this.id = id;
        this.groupId = groupId;
        this.description = description;
        this.payerEmail = payerEmail;
        this.participantEmails = new ArrayList<>(participantEmails);
        this.amount = amount;
        this.currency = currency;
        this.date = date;
        this.splitStrategy = splitStrategy;
        this.originalAmount = originalAmount;
        this.originalCurrency = originalCurrency;
        this.exchangeRate = exchangeRate;
    }

    /** What each person owes for this expense. */
    public Map<String, BigDecimal> getShares() {
        return splitStrategy.split(amount, participantEmails);
    }

    public String getId() {
        return id;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getDescription() {
        return description;
    }

    public String getPayerEmail() {
        return payerEmail;
    }

    public List<String> getParticipantEmails() {
        return new ArrayList<>(participantEmails);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public String getOriginalCurrency() {
        return originalCurrency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }
}
