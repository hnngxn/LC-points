package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.StaffForm;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.service.StaffAdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Staff admin page: list current and archived staff, add, edit, archive and restore.
 */
@Controller
@RequestMapping("/admin/staff")
public class StaffAdminController {

    private final StaffAdminService staffAdmin;

    /**
     * @param staffAdmin staff add/edit/archive logic
     */
    public StaffAdminController(StaffAdminService staffAdmin) {
        this.staffAdmin = staffAdmin;
    }

    /**
     * Lists current staff, or archived staff when {@code archived=true}.
     *
     * @param archived show the archived list instead
     * @param model    view model
     * @return the staff list template
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "false") boolean archived, Model model) {
        var current = staffAdmin.activeStaff();
        var past = staffAdmin.archivedStaff();
        model.addAttribute("staff", archived ? past : current);
        model.addAttribute("showingArchived", archived);
        model.addAttribute("activeCount", current.size());
        model.addAttribute("archivedCount", past.size());
        return "staff-list";
    }

    /**
     * Shows an empty add form.
     *
     * @param from  "reset" when opened from the semester reset page
     * @param model view model
     * @return the staff form template
     */
    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) String from, Model model) {
        return showForm(model, new StaffForm(), null, from);
    }

    /**
     * Shows the edit form for one staff member.
     *
     * @param id    staff id
     * @param model view model
     * @return the staff form template
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        StaffInfo person = staffAdmin.get(id);
        model.addAttribute("active", person.isActive());
        return showForm(model, StaffForm.from(person), id, null);
    }

    /**
     * Adds a staff member. On a problem, the form comes back with the typed values and an error.
     *
     * @return redirect to the staff list (or the reset page), or the form with an error
     */
    @PostMapping
    public String create(@ModelAttribute("form") StaffForm form,
                         @RequestParam(required = false) String from,
                         Model model, RedirectAttributes redirect) {
        try {
            StaffInfo saved = staffAdmin.create(form);
            redirect.addFlashAttribute("message", "Added " + saved.getFullName()
                    + " with " + saved.getCurrentPoints() + " points.");
            return "reset".equals(from) ? "redirect:/admin/reset" : "redirect:/admin/staff";
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            return showForm(model, form, null, from);
        }
    }

    /**
     * Saves changes to a staff member.
     *
     * @return redirect to the staff list, or the form with an error
     */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") StaffForm form,
                         Model model, RedirectAttributes redirect) {
        try {
            StaffInfo saved = staffAdmin.update(id, form);
            redirect.addFlashAttribute("message", "Saved changes to " + saved.getFullName() + ".");
            return "redirect:/admin/staff";
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            model.addAttribute("active", staffAdmin.get(id).isActive());
            return showForm(model, form, id, null);
        }
    }

    /**
     * Archives a staff member.
     *
     * @return redirect to the current staff list
     */
    @PostMapping("/{id}/archive")
    public String archive(@PathVariable Long id, RedirectAttributes redirect) {
        StaffInfo person = staffAdmin.archive(id);
        redirect.addFlashAttribute("message", "Archived " + person.getFullName()
                + ". Their point history is kept.");
        return "redirect:/admin/staff";
    }

    /**
     * Restores an archived staff member.
     *
     * @return redirect to the current staff list
     */
    @PostMapping("/{id}/restore")
    public String restore(@PathVariable Long id, RedirectAttributes redirect) {
        StaffInfo person = staffAdmin.restore(id);
        redirect.addFlashAttribute("message", "Restored " + person.getFullName() + ".");
        return "redirect:/admin/staff";
    }

    private String showForm(Model model, StaffForm form, Long id, String from) {
        model.addAttribute("form", form);
        model.addAttribute("staffId", id);
        model.addAttribute("from", from);
        model.addAttribute("programs", staffAdmin.programOptions());
        return "staff-form";
    }
}