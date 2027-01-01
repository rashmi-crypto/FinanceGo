package com.rashmi.FinanceGo.entity;

import com.rashmi.FinanceGo.crypto.EncryptedBigDecimalConverter;
import com.rashmi.FinanceGo.crypto.EncryptedLocalDateConverter;
import com.rashmi.FinanceGo.crypto.EncryptedLocalDateTimeConverter;
import com.rashmi.FinanceGo.crypto.EncryptedStringConverter;
import com.rashmi.FinanceGo.crypto.EncryptedTransactionTypeConverter;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Convert(converter = EncryptedTransactionTypeConverter.class)
    @Column(nullable = false)
    private TransactionType type;

    @Convert(converter = EncryptedBigDecimalConverter.class)
    @Column(nullable = false)
    private BigDecimal amount;

    @Convert(converter = EncryptedStringConverter.class)
    private String note;

    @Convert(converter = EncryptedLocalDateConverter.class)
    @Column(nullable = false)
    private LocalDate date;

    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Transaction() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}