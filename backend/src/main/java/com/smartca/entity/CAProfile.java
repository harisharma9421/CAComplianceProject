package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ca_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CAProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ca_id")
    private UUID caId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "firm_name", nullable = false)
    private String firmName;

    @Column(name = "license_number", nullable = false, unique = true)
    private String licenseNumber;

    @OneToMany(mappedBy = "caProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Client> clients;

    @OneToMany(mappedBy = "caProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Subscription> subscriptions;
}
