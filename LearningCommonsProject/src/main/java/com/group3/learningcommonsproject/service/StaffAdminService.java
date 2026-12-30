package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.StaffForm;
import com.group3.learningcommonsproject.entity.Program;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

/**
 * Adds, edits, archives and restores staff members.
 * Archived staff keep their point history but are hidden from day-to-day lists.
 */
@Service
public class StaffAdminService {

    /** Starting balance for a new hire. */
    public static final int NEW_HIRE_POINTS = 65;

    /** Starting balance for a returning staff member. */
    public static final int RETURNING_POINTS = 70;

    private static final Sort BY_NAME = Sort.by("fullName", "id");

    private final StaffInfoRepository staff;
    private final ProgramRepository programs;

    /**
     * @param staff    staff records
     * @param programs Learning Commons programs
     */
    public StaffAdminService(StaffInfoRepository staff, ProgramRepository programs) {
        this.staff = staff;
        this.programs = programs;
    }

    /** @return current (not archived) staff, by name */
    public List<StaffInfo> activeStaff() {
        return staff.findByActiveTrue(BY_NAME);
    }

    /** @return archived staff, by name */
    public List<StaffInfo> archivedStaff() {
        return staff.findByActiveFalse(BY_NAME);
    }

    /** @return every program, by name, for the program dropdowns */
    public List<Program> programOptions() {
        return programs.findAll(Sort.by("programName"));
    }

    /**
     * @param id staff id
     * @return the staff member
     * @throws ResponseStatusException 404 when no staff member has that id
     */
    public StaffInfo get(Long id) {
        return staff.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found."));
    }

    /**
     * Adds a staff member with a 65 (new hire) or 70 (returning) starting balance.
     *
     * @param form values from the add form
     * @return the saved staff member
     * @throws ResponseStatusException 400 when a required value is missing or invalid
     */
    @Transactional
    public StaffInfo create(StaffForm form) {
        validate(form, null);
        StaffInfo person = new StaffInfo();
        apply(form, person);
        person.setActive(true);
        person.setCurrentPoints("RETURNING".equals(form.getStartingStatus())
                ? RETURNING_POINTS : NEW_HIRE_POINTS);
        return staff.save(person);
    }

    /**
     * Updates a staff member's details. Points are not changed here.
     *
     * @param id   staff id
     * @param form values from the edit form
     * @return the saved staff member
     */
    @Transactional
    public StaffInfo update(Long id, StaffForm form) {
        StaffInfo person = get(id);
        validate(form, id);
        apply(form, person);
        return staff.save(person);
    }

    /**
     * Archives a staff member: hidden from lists, history kept.
     *
     * @param id staff id
     * @return the archived staff member
     */
    @Transactional
    public StaffInfo archive(Long id) {
        StaffInfo person = get(id);
        person.setActive(false);
        return staff.save(person);
    }

    /**
     * Archives everyone marked "Not continuing" in a semester reset.
     *
     * @param ids staff ids to archive; unknown ids are skipped
     */
    @Transactional
    public void archiveAll(java.util.Collection<Long> ids) {
        staff.findAllById(ids).forEach(person -> person.setActive(false));
    }

    /**
     * Brings an archived staff member back to the current list.
     *
     * @param id staff id
     * @return the restored staff member
     */
    @Transactional
    public StaffInfo restore(Long id) {
        StaffInfo person = get(id);
        person.setActive(true);
        return staff.save(person);
    }

    private void validate(StaffForm form, Long id) {
        require(form.getFullName(), "Full name");
        require(form.getEmail(), "Email");
        require(form.getPosition1(), "Position");
        require(form.getSupervisor1(), "Supervisor");
        if (form.getProgram1Id() == null) {
            throw bad("Program is required.");
        }
        checkEmail(form.getEmail(), "Email");
        checkEmail(form.getSupervisor1Email(), "Supervisor email");
        checkEmail(form.getSupervisor2Email(), "Second supervisor email");

        String name = form.getFullName().strip();
        boolean taken = staff.findByFullNameIgnoreCase(name).stream()
                .anyMatch(other -> other.isActive() && !Objects.equals(other.getId(), id));
        if (taken) {
            throw bad("A current staff member is already named " + name + ".");
        }
    }

    private void apply(StaffForm form, StaffInfo person) {
        person.setFullName(form.getFullName().strip());
        person.setEmail(form.getEmail().strip());
        person.setPosition1(form.getPosition1().strip());
        person.setSupervisor1(form.getSupervisor1().strip());
        person.setSupervisor1Email(blankToNull(form.getSupervisor1Email()));
        person.setPosition2(blankToNull(form.getPosition2()));
        person.setSupervisor2(blankToNull(form.getSupervisor2()));
        person.setSupervisor2Email(blankToNull(form.getSupervisor2Email()));

        Long second = form.getProgram2Id();
        if (second != null && second.equals(form.getProgram1Id())) {
            second = null;
        }
        person.setProgram1Id(form.getProgram1Id());
        person.setProgram2Id(second);

        // Keep the programs set in step, since the program filters use it.
        person.getPrograms().clear();
        person.getPrograms().addAll(programs.findAllById(
                second == null ? List.of(form.getProgram1Id()) : List.of(form.getProgram1Id(), second)));
    }

    private static void require(String value, String label) {
        if (value == null || value.isBlank()) {
            throw bad(label + " is required.");
        }
    }

    private static void checkEmail(String value, String label) {
        if (value != null && !value.isBlank() && !value.strip().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw bad(label + " doesn't look like an email address.");
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}