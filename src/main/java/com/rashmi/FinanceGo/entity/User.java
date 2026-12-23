package com.rashmi.FinanceGo.entity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    public User(){}

    private byte[] kdfSalt;
    private Integer kdfMemoryKb;
    private Integer kdfIterations;
    private Integer kdfParallelism;
    private byte[] wrappedKeyPassword;
    private byte[] wrappedKeyRecovery;

    public byte[] getKdfSalt() {
        return kdfSalt;
    }

    public void setKdfSalt(byte[] kdfSalt) {
        this.kdfSalt = kdfSalt;
    }

    public Integer getKdfMemoryKb() {
        return kdfMemoryKb;
    }

    public void setKdfMemoryKb(Integer kdfMemoryKb) {
        this.kdfMemoryKb = kdfMemoryKb;
    }

    public Integer getKdfIterations() {
        return kdfIterations;
    }

    public void setKdfIterations(Integer kdfIterations) {
        this.kdfIterations = kdfIterations;
    }

    public Integer getKdfParallelism() {
        return kdfParallelism;
    }

    public void setKdfParallelism(Integer kdfParallelism) {
        this.kdfParallelism = kdfParallelism;
    }

    public byte[] getWrappedKeyPassword() {
        return wrappedKeyPassword;
    }

    public void setWrappedKeyPassword(byte[] wrappedKeyPassword) {
        this.wrappedKeyPassword = wrappedKeyPassword;
    }

    public byte[] getWrappedKeyRecovery() {
        return wrappedKeyRecovery;
    }

    public void setWrappedKeyRecovery(byte[] wrappedKeyRecovery) {
        this.wrappedKeyRecovery = wrappedKeyRecovery;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,unique = true)
    private String email;
    @Column(nullable=false)
    private String passwordHash;
    @Column(nullable = false)
    private String fullName;
    @Column(nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    @PrePersist
    protected void onCreate()
    {
        this.createdAt=LocalDateTime.now();
    }
}
