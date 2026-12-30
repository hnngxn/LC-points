package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.StaffForm;
import com.group3.learningcommonsproject.entity.Program;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for adding, editing and archiving staff. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StaffAdminServiceTest {

    @Mock StaffInfoRepository staff;
    @Mock ProgramRepository programs;
    @InjectMocks StaffAdminService service;

    private Program peerTutoring;

    @BeforeEach
    void setUp() {
        peerTutoring = new Program();
        peerTutoring.setId(7L);
        peerTutoring.setProgramName("Peer Tutoring");
        when(staff.save(any(StaffInfo.class))).thenAnswer(call -> call.getArgument(0));
        when(programs.findAllById(any())).thenReturn(List.of(peerTutoring));
    }

    private StaffForm validForm() {
        StaffForm form = new StaffForm();
        form.setFullName("  Anika Patel ");
        form.setEmail("apatel@mail.uc.edu");
        form.setPosition1("Front Desk");
        form.setSupervisor1("Dave Hernandez");
        form.setSupervisor1Email("dhernandez@mail.uc.edu");
        form.setProgram1Id(7L);
        return form;
    }

    @Test
    void newHireStartsAt65WithTheirProgram() {
        StaffInfo saved = service.create(validForm());

        assertThat(saved.getCurrentPoints()).isEqualTo(65);
        assertThat(saved.isActive()).isTrue();
        assertThat(saved.getFullName()).isEqualTo("Anika Patel");
        assertThat(saved.getProgram1Id()).isEqualTo(7L);
        assertThat(saved.getPrograms()).containsExactly(peerTutoring);
        assertThat(saved.getSupervisor1Email()).isEqualTo("dhernandez@mail.uc.edu");
    }

    @Test
    void returningStaffStartsAt70() {
        StaffForm form = validForm();
        form.setStartingStatus("RETURNING");

        assertThat(service.create(form).getCurrentPoints()).isEqualTo(70);
    }

    @Test
    void missingProgramIsRejectedAndNothingIsSaved() {
        StaffForm form = validForm();
        form.setProgram1Id(null);

        assertThatThrownBy(() -> service.create(form))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Program is required");
        verify(staff, never()).save(any());
    }

    @Test
    void badSupervisorEmailIsRejected() {
        StaffForm form = validForm();
        form.setSupervisor1Email("not-an-email");

        assertThatThrownBy(() -> service.create(form))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Supervisor email");
    }

    @Test
    void duplicateCurrentNameIsRejected() {
        StaffInfo existing = new StaffInfo();
        existing.setId(1L);
        existing.setActive(true);
        when(staff.findByFullNameIgnoreCase("Anika Patel")).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create(validForm()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("already named");
    }

    @Test
    void archiveHidesStaffAndRestoreBringsThemBack() {
        StaffInfo person = new StaffInfo();
        person.setId(3L);
        person.setActive(true);
        when(staff.findById(3L)).thenReturn(Optional.of(person));

        assertThat(service.archive(3L).isActive()).isFalse();
        assertThat(service.restore(3L).isActive()).isTrue();
    }
}