package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "userdetails")
public class UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "userid")
    private Integer userid;

    @Column(name = "fullname", nullable = false, length = 100)
    private String fullname;

    @Column(name = "emailid", nullable = false, unique = true, length = 100)
    private String emailid;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "phoneno", nullable = false, unique = true, length = 10)
    private String phoneno;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role", nullable = false)
    private UserRole role;

    @Column(name = "accountstatus", length = 50)
    private String accountstatus = "ACTIVE";

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    // Getters and Setters...
    public Integer getUserid() { return userid; }
    public void setUserid(Integer userid) { this.userid = userid; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getEmailid() { return emailid; }
    public void setEmailid(String emailid) { this.emailid = emailid; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhoneno() { return phoneno; }
    public void setPhoneno(String phoneno) { this.phoneno = phoneno; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public String getAccountstatus() { return accountstatus; }
    public void setAccountstatus(String accountstatus) { this.accountstatus = accountstatus; }

    public OffsetDateTime getCreatedat() { return createdat; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
