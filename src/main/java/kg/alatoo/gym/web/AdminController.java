package kg.alatoo.gym.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.MembershipType;
import kg.alatoo.gym.domain.PremiumMember;
import kg.alatoo.gym.dto.MemberForm;
import kg.alatoo.gym.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Admin panel (management flow): members, trainers, classes, queues, report. */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final MemberService memberService;
    private final TrainerService trainerService;
    private final ClassService classService;
    private final EntranceService entranceService;
    private final ServiceRequestService requestService;
    private final ReportService reportService;
    private final String adminPassword;

    public AdminController(MemberService memberService, TrainerService trainerService, ClassService classService,
                           EntranceService entranceService, ServiceRequestService requestService,
                           ReportService reportService, @Value("${gym.admin.password}") String adminPassword) {
        this.memberService = memberService;
        this.trainerService = trainerService;
        this.classService = classService;
        this.entranceService = entranceService;
        this.requestService = requestService;
        this.reportService = reportService;
        this.adminPassword = adminPassword;
    }

    // ------------------------------------------------------------ login
    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String password, HttpServletRequest request, RedirectAttributes ra) {
        boolean ok = MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                adminPassword.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            ra.addFlashAttribute("error", "Wrong password");
            return "redirect:/admin/login";
        }
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute(AuthInterceptor.ADMIN, Boolean.TRUE);
        return "redirect:/admin";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ------------------------------------------------------------ dashboard
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("report", reportService.build());
        return "admin/dashboard";
    }

    // ------------------------------------------------------------ members
    @GetMapping("/members")
    public String members(@RequestParam(required = false) String q,
                          @RequestParam(required = false) MembershipType type,
                          @RequestParam(required = false) String sort, Model model) {
        model.addAttribute("members", memberService.search(q, type, sort));
        model.addAttribute("types", MembershipType.values());
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("sort", sort == null ? "id" : sort);
        return "admin/members";
    }

    @GetMapping("/members/new")
    public String newMemberPage(Model model) {
        fillMemberForm(model, new MemberForm(), "/admin/members", false, null);
        return "admin/member-form";
    }

    @PostMapping("/members")
    public String createMember(@ModelAttribute("form") MemberForm form, RedirectAttributes ra) {
        FitnessMember m = memberService.register(form);
        ra.addFlashAttribute("info", "Member " + m.getId() + " created.");
        return "redirect:/admin/members/" + m.getId();
    }

    @GetMapping("/members/{id}")
    public String memberPage(@PathVariable String id, Model model) {
        MemberProfile p = memberService.profile(id);
        model.addAttribute("p", p);
        model.addAttribute("trainers", trainerService.findAll());
        model.addAttribute("canChangeType", p.member().getClass() == FitnessMember.class);
        model.addAttribute("isPremium", p.member() instanceof PremiumMember);
        return "admin/member";
    }

    @GetMapping("/members/{id}/edit")
    public String editMemberPage(@PathVariable String id, Model model) {
        FitnessMember m = memberService.get(id);
        fillMemberForm(model, MemberForm.from(m), "/admin/members/" + id + "/edit", true, id);
        return "admin/member-form";
    }

    @PostMapping("/members/{id}/edit")
    public String editMember(@PathVariable String id, @ModelAttribute("form") MemberForm form,
                             RedirectAttributes ra) {
        memberService.update(id, form);
        ra.addFlashAttribute("info", "Member " + id + " updated.");
        return "redirect:/admin/members/" + id;
    }

    @PostMapping("/members/{id}/type")
    public String changeType(@PathVariable String id, @RequestParam MembershipType type, RedirectAttributes ra) {
        memberService.changeType(id, type);
        ra.addFlashAttribute("info", "Type changed to " + type + ".");
        return "redirect:/admin/members/" + id;
    }

    @PostMapping("/members/{id}/trainer")
    public String assignTrainer(@PathVariable String id, @RequestParam(required = false) String license,
                                RedirectAttributes ra) {
        trainerService.assign(id, license);
        ra.addFlashAttribute("info", "Trainer updated.");
        return "redirect:/admin/members/" + id;
    }

    @PostMapping("/members/{id}/delete")
    public String deleteMember(@PathVariable String id, RedirectAttributes ra) {
        memberService.delete(id);
        ra.addFlashAttribute("info", "Member " + id + " deleted.");
        return "redirect:/admin/members";
    }

    private void fillMemberForm(Model model, MemberForm form, String action, boolean editing, String id) {
        model.addAttribute("form", form);
        model.addAttribute("action", action);
        model.addAttribute("editing", editing);
        model.addAttribute("memberId", id);
        model.addAttribute("types", MembershipType.values());
        model.addAttribute("trainers", trainerService.findAll());
    }

    // ------------------------------------------------------------ trainers
    @GetMapping("/trainers")
    public String trainers(Model model) {
        model.addAttribute("trainers", trainerService.list());
        return "admin/trainers";
    }

    @PostMapping("/trainers")
    public String createTrainer(@RequestParam String license, @RequestParam String name,
                                @RequestParam String specialization, RedirectAttributes ra) {
        trainerService.create(license, name, specialization);
        ra.addFlashAttribute("info", "Trainer " + license + " added.");
        return "redirect:/admin/trainers";
    }

    @PostMapping("/trainers/{license}/edit")
    public String editTrainer(@PathVariable String license, @RequestParam String name,
                              @RequestParam String specialization, RedirectAttributes ra) {
        trainerService.update(license, name, specialization);
        ra.addFlashAttribute("info", "Trainer " + license + " updated.");
        return "redirect:/admin/trainers";
    }

    @PostMapping("/trainers/{license}/delete")
    public String deleteTrainer(@PathVariable String license, RedirectAttributes ra) {
        trainerService.delete(license);
        ra.addFlashAttribute("info", "Trainer " + license + " deleted.");
        return "redirect:/admin/trainers";
    }

    // ------------------------------------------------------------ classes
    @GetMapping("/classes")
    public String classes(Model model) {
        model.addAttribute("classes", classService.list(null));
        return "admin/classes";
    }

    @PostMapping("/classes")
    public String createClass(@RequestParam String title, @RequestParam Integer capacity, RedirectAttributes ra) {
        var c = classService.create(title, capacity);
        ra.addFlashAttribute("info", "Class " + c.getId() + " created.");
        return "redirect:/admin/classes";
    }

    @GetMapping("/classes/{id}")
    public String classPage(@PathVariable String id, Model model) {
        model.addAttribute("c", classService.get(id));
        model.addAttribute("participants", classService.participants(id));
        model.addAttribute("members", memberService.search(null, null, "name"));
        return "admin/class";
    }

    @PostMapping("/classes/{id}/edit")
    public String editClass(@PathVariable String id, @RequestParam String title, @RequestParam Integer capacity,
                            RedirectAttributes ra) {
        classService.update(id, title, capacity);
        ra.addFlashAttribute("info", "Class " + id + " updated.");
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/classes/{id}/delete")
    public String deleteClass(@PathVariable String id, RedirectAttributes ra) {
        classService.delete(id);
        ra.addFlashAttribute("info", "Class " + id + " deleted.");
        return "redirect:/admin/classes";
    }

    @PostMapping("/classes/{id}/enroll")
    public String enrollMember(@PathVariable String id, @RequestParam String memberId, RedirectAttributes ra) {
        classService.enroll(memberId, id);
        ra.addFlashAttribute("info", "Member " + memberId + " enrolled.");
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/classes/{id}/remove")
    public String removeMember(@PathVariable String id, @RequestParam String memberId, RedirectAttributes ra) {
        classService.leave(memberId, id);
        ra.addFlashAttribute("info", "Member " + memberId + " removed from the class.");
        return "redirect:/admin/classes/" + id;
    }

    // ------------------------------------------------------------ queues
    @GetMapping("/queue")
    public String queue(Model model) {
        model.addAttribute("waiting", entranceService.waiting());
        model.addAttribute("pending", requestService.pending());
        model.addAttribute("processed", requestService.processed());
        return "admin/queue";
    }

    @PostMapping("/queue/admit")
    public String admit(RedirectAttributes ra) {
        var next = entranceService.admitNext();
        if (next.isPresent()) ra.addFlashAttribute("info", next.get().getName() + " is admitted, visit registered.");
        else ra.addFlashAttribute("error", "Nobody is waiting at the entrance.");
        return "redirect:/admin/queue";
    }

    @PostMapping("/queue/process")
    public String process(RedirectAttributes ra) {
        var next = requestService.processNext();
        if (next.isPresent()) ra.addFlashAttribute("info", "Request " + next.get() + " -> " + next.get().getStatus());
        else ra.addFlashAttribute("error", "No pending requests.");
        return "redirect:/admin/queue";
    }
}
