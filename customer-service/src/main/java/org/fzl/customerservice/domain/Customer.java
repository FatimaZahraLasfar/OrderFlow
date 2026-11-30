package org.fzl.customerservice.domain;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "customers")
public class Customer {
    @Id private String id;
    @NotBlank private String name;
    @NotBlank private String address;
    @Email @NotBlank private String email;
    @NotBlank private String phone;

    public Customer() {}
    public Customer(String id, String name, String address, String email, String phone) {
        this.id = id; this.name = name; this.address = address; this.email = email; this.phone = phone;
    }

    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getAddress() { return address; } public void setAddress(String address) { this.address = address; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
}