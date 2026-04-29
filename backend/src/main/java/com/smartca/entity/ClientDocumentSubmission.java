package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Links a {@link ClientServiceRequest} slot (template) to the actual
 * {@link Document} the client uploaded for that slot. One submission per
 * (request, template) pair; uploading again replaces the document reference.
 */
@Entity
@Table(
        name = "client_document_submissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cds_request_template",
                        columnNames = {"request_id", "template_id"})
        },
        indexes = {
                @Index(name = "idx_cds_request", columnList = "request_id"),
                @Index(name = "idx_cds_document", columnList = "document_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDocumentSubmission extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cds_request"))
    private ClientServiceRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cds_template"))
    private ServiceDocumentTemplate template;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cds_document"))
    private Document document;
}
