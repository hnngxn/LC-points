package com.group3.learningcommonsproject.dto;

import com.group3.learningcommonsproject.entity.Program;
import com.group3.learningcommonsproject.entity.StaffInfo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Values typed into the add/edit staff form on the Staff admin page.
 */
@Getter
@Setter
@NoArgsConstructor
public class StaffForm {

    /** Staff member's full name. */
    private String fullName;

    /** Staff member's email, used for their point entry notifications. */
    private String email;

    /** Main position. */
    private String position1;

    /** Supervisor for the main position. */
    private String supervisor1;

    /** Email for the main supervisor; optional. */
    private String supervisor1Email;

    /** Program for the main position. */
    private Long program1Id;

    /** Second position; optional. */
    private String position2;

    /** Supervisor for the second position; optional. */
    private String supervisor2;

    /** Email for the second supervisor; optional. */
    private String supervisor2Email;

    /** Program for the second position; optional. */
    private Long program2Id;

    /** NEW (65 points) or RETURNING (70 points); only used when adding. */
    private String startingStatus = "NEW";

    /**
     * Fills the form from an existing staff record, for editing.
     *
     * @param staff the saved staff member
     * @return a form holding that staff member's current values
     */
    public static StaffForm from(StaffInfo staff) {
        StaffForm form = new StaffForm();
        form.setFullName(staff.getFullName());
        form.setEmail(staff.getEmail());
        form.setPosition1(staff.getPosition1());
        form.setSupervisor1(staff.getSupervisor1());
        form.setSupervisor1Email(staff.getSupervisor1Email());
        form.setPosition2(staff.getPosition2());
        form.setSupervisor2(staff.getSupervisor2());
        form.setSupervisor2Email(staff.getSupervisor2Email());
        // Older records only have the programs set, so fall back to it in name order.
        List<Long> fromSet = staff.getPrograms().stream()
                .sorted(java.util.Comparator.comparing(Program::getProgramName))
                .map(Program::getId).toList();
        form.setProgram1Id(staff.getProgram1Id() != null ? staff.getProgram1Id()
                : (fromSet.isEmpty() ? null : fromSet.get(0)));
        form.setProgram2Id(staff.getProgram2Id() != null ? staff.getProgram2Id()
                : (staff.getProgram1Id() == null && fromSet.size() > 1 ? fromSet.get(1) : null));
        return form;
    }
}