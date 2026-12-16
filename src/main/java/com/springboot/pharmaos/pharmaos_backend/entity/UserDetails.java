package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "userdetails")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserDetails {
    @Id
    @Column(name = "userid")
    private String userid;

    @Column(name = "fullname", nullable = false, length = 100)
    private String fullname;

    @Column(name = "emailid", nullable = false, unique = true, length = 100)
    private String emailid;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "phoneno", nullable = false, unique = true, length = 10)
    private String phoneno;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role", nullable = false)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserRole role;

    @Column(name = "organization_name", length = 255)
    private String organizationName;

    @Column(name = "contact_person_name", length = 255)
    private String contactPersonName;

    @Column(name = "contact_person_phone", length = 50)
    private String contactPersonPhone;

    @Column(name = "registered_address", columnDefinition = "text")
    private String registeredAddress;

    @Column(name = "accountstatus", length = 50)
    private String accountstatus = "ACTIVE";

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;//as it is generated automatically by the database, we don't need a setter method

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;//as it is generated automatically by the database, we don't need a setter method

    @Column(name = "documentverificationstatus", length = 20)
    private String documentverificationstatus = "PENDING";

    @Column(name = "licensenumber", length = 100)
    private String licensenumber;

    @Column(name = "document_url", columnDefinition = "text")
    private String documentUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private UserDetails reviewedBy;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;//as it is generated automatically by the database, we don't need a setter method

    @Column(name = "reviewer_comments", columnDefinition = "text")
    private String reviewerComments;



    // Getters and Setters...
    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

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

    public String getDocumentverificationstatus() {
        return documentverificationstatus;
    }public void setDocumentverificationstatus(String documentverificationstatus) {
        this.documentverificationstatus = documentverificationstatus;
    }

    public String getLicensenumber() { return licensenumber; }
    public void setLicensenumber(String licensenumber) { this.licensenumber = licensenumber; }

    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }

    public UserDetails getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(UserDetails reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getReviewerComments() {
        return reviewerComments;
    }public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }

    public OffsetDateTime getReviewedAt() {
        return reviewedAt;
    }
    public void setReviewedAt(OffsetDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getOrganizationName() {
        return organizationName;
    }public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getContactPersonPhone() {
        return contactPersonPhone;
    }public void setContactPersonPhone(String contactPersonPhone) {
        this.contactPersonPhone = contactPersonPhone;
    }

    public String getRegisteredAddress() {
        return registeredAddress;
    }public void setRegisteredAddress(String registeredAddress) {
        this.registeredAddress = registeredAddress;
    }
}
