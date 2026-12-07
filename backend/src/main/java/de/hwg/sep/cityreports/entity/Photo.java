package de.hwg.sep.cityreports.entity;

import jakarta.persistence.*;

/** Image bytes are loaded only by the photo endpoint, never through Report. */
@Entity
@Table(name = "photo")
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private Report report;

    @Column(nullable = false, length = 50)
    private String mimeType;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] bytes;

    public Long getId() {
        return id;
    }

    public Report getReport() {
        return report;
    }

    public void setReport(Report value) {
        report = value;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String value) {
        mimeType = value;
    }

    public byte[] getBytes() {
        return bytes == null ? null : bytes.clone();
    }

    public void setBytes(byte[] value) {
        bytes = value == null ? null : value.clone();
    }
}
