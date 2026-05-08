package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "inquiries")
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "consumer_id", nullable = false)
    private Consumer consumer;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean readByFarmer = false;

    @OneToMany(mappedBy = "inquiry", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<InquiryMessage> messages = new ArrayList<>();

    public Inquiry() {}

    public Inquiry(Consumer consumer, Farmer farmer, Product product, String subject) {
        this.consumer = consumer;
        this.farmer = farmer;
        this.product = product;
        this.subject = subject;
        this.createdAt = LocalDateTime.now();
    }

    public void addMessage(InquiryMessage msg) {
        messages.add(msg);
        msg.setInquiry(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Consumer getConsumer() { return consumer; }
    public void setConsumer(Consumer consumer) { this.consumer = consumer; }
    public Farmer getFarmer() { return farmer; }
    public void setFarmer(Farmer farmer) { this.farmer = farmer; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Boolean getReadByFarmer() { return readByFarmer; }
    public void setReadByFarmer(Boolean readByFarmer) { this.readByFarmer = readByFarmer; }
    public List<InquiryMessage> getMessages() { return messages; }
    public void setMessages(List<InquiryMessage> messages) { this.messages = messages; }
}
