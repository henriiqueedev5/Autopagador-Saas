package com.autopagador.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "access_grants", uniqueConstraints = {
  @UniqueConstraint(columnNames = {"user_id", "product_id"})
})
public class AccessGrant {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne(optional = false)
  @JoinColumn(name = "product_id")
  private Product product;

  @OneToOne(optional = false)
  @JoinColumn(name = "payment_id")
  private Payment payment;

  @Column(nullable = false)
  private Instant grantedAt = Instant.now();

  public Long getId() {
    return id;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Product getProduct() {
    return product;
  }

  public void setProduct(Product product) {
    this.product = product;
  }

  public Payment getPayment() {
    return payment;
  }

  public void setPayment(Payment payment) {
    this.payment = payment;
  }

  public Instant getGrantedAt() {
    return grantedAt;
  }
}
