package com.group3.learningcommonsproject.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a staff member and their Learning Commons employment details.
 */
@Entity
@Table(name = "staff_information")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffInfo {
    /** Database-generated staff record identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, name = "id")
    private Long id;

    /** Staff member's full name. */
    @Column(nullable = false, name = "Full_Name")
    private String fullName;

    /** Staff member's email address. */
    @Column(nullable = false, name = "email")
    private String email;

    /** First assigned position. */
    @Column(nullable = false, name = "Position_1")
    private String position1;

    /** Supervisor for the first position. */
    @Column(nullable = false, name = "Supervisor_1")
    private String supervisor1;

    /** Optional second assigned position. */
    @Column(name = "Position_2")
    private String position2;

    /** Optional supervisor for the second position. */
    @Column(name = "Supervisor_2")
    private String supervisor2;

    /** Current point balance; may be absent in the database. */
    @Column(name = "Current_Points")
    private Integer currentPoints;
    @ManyToMany
    @JoinTable(name = "staff_programs",
            joinColumns = @JoinColumn(name = "staff_id"),
            inverseJoinColumns = @JoinColumn(name = "program_id"))
    private java.util.Set<Program> programs = new java.util.HashSet<>();


    /** Whether the staff member's email address has been verified. */
    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    /** False once the staff member is archived; archived staff are hidden from lists. */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /** Email for Supervisor_1, used for point entry notifications. */
    @Column(name = "supervisor1_email")
    private String supervisor1Email;

    /** Email for Supervisor_2, used for point entry notifications. */
    @Column(name = "supervisor2_email")
    private String supervisor2Email;

    /** Program for the main position (also kept in the programs set for filtering). */
    @Column(name = "program1_id")
    private Long program1Id;

    /** Program for the second position, if any. */
    @Column(name = "program2_id")
    private Long program2Id;

}