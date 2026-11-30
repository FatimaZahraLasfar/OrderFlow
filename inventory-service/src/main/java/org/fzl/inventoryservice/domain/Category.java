package org.fzl.inventoryservice.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {
    @Id private String id;
    private String name;
    @Column(length = 1000) private String description;

    public Category() {}
    public Category(String id, String name, String description) { this.id=id; this.name=name; this.description=description; }

    public String getId() { return id; } public void setId(String id) { this.id=id; }
    public String getName() { return name; } public void setName(String n) { this.name=n; }
    public String getDescription() { return description; } public void setDescription(String d) { this.description=d; }
}