package org.example.model;

import org.example.interfaces.Identifiable;

import java.time.LocalDateTime;

public class Mod implements Identifiable {
    private Long id;
    private Order order;
    private String fileLink;
    private String version;
    private LocalDateTime uploadedAt;

    public Mod(Long id, Order order, String fileLink, String version) {
        this.id = id;
        this.order = order;
        this.fileLink = fileLink;
        this.version = version;
        this.uploadedAt = LocalDateTime.now();
    }

    @Override public Long getId() { return id; }
    public Order getOrder() { return order; }
    public String getFileLink() { return fileLink; }
    public String getVersion() { return version; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
}