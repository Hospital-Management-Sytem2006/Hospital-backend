
package com.hospital.hospital_management.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

import com.hospital.hospital_management.entity.base.BaseEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder 
@Entity
@Table(name = "laboratory_results")
public class LaboratoryResult extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "laboratory_id", nullable = false, unique = true)
    private Laboratory laboratory;

    @Column(length = 2000)
    private String resultDetails;

    private String resultFileUrl;   // uploaded PDF path

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    private LocalDateTime resultDate;
}