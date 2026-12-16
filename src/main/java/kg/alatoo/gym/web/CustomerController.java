package kg.alatoo.gym.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.MembershipType;
import kg.alatoo.gym.domain.ServiceRequest;
import kg.alatoo.gym.dto.MemberForm;
import kg.alatoo.gym.service.ClassService;
import kg.alatoo.gym.service.EntranceService;
import kg.alatoo.gym.service.MemberService;
import kg.alatoo.gym.service.ServiceRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

/** Customer flow: log in with the member id, sign up, check in, classes, renewal, requests. */
@Controller
@RequestMapping("/customer")
public class CustomerController {
    private final MemberService memberService;
    private final ClassService classService;
    private final EntranceService entranceService;
    private final ServiceRequestService requestService;

    public CustomerController(MemberService memberService, ClassService classService,
                              EntranceService entranceService, ServiceRequestService requestService) {
        this.memberService = memberService;
        this.classService = classService;
        this.entranceService = entranceService;
        this.requestService = requestService;
    }

    // ------------------------------------------------------------ login / sign up
    @GetMapping("/login")
    public String loginPage() {
        return "customer/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String memberId, HttpServletRequest request, RedirectAttributes ra) {
        String id = memberId.trim().toUpperCase(Locale.ROOT);
        if (!memberService.exists(id)) {
            ra.addFlashAttribute("error", "Member " + id + " not found");
            return "redirect:/customer/login";
        }
        startSession(request, id);
        return "redirect:/customer";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("form", new MemberForm());
        model.addAttribute("types", MembershipType.values());
        model.addAttribute("prices", MemberService.PRICES);
        return "customer/signup";
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute("form") MemberForm form, HttpServletRequest request) {
        FitnessMember m = memberService.signUp(form);
        startSession(request, m.getId());
        return "redirect:/customer";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private static void startSession(HttpServletRequest request, String memberId) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();            // new session id after login
        request.getSession(true).setAttribute(AuthInterceptor.MEMBER_ID, memberId);
    }

    // ------------------------------------------------------------ dashboard and actions
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        String id = memberId(session);
        model.addAttribute("p", memberService.profile(id));
        model.addAttribute("classes", classService.list(id));
        model.addAttribute("requestTypes", ServiceRequest.Type.values());
        return "customer/dashboard";
    }

    @PostMapping("/arrive")
    public String arrive(HttpSession session, RedirectAttributes ra) {
        entranceService.arrive(memberId(session));
        ra.addFlashAttribute("info", "You are in the entrance queue. The administrator will let you in.");
        return "redirect:/customer";
    }

    @PostMapping("/classes/{classId}/enroll")
    public String enroll(@PathVariable String classId, HttpSession session, RedirectAttributes ra) {
        classService.enroll(memberId(session), classId);
        ra.addFlashAttribute("info", "You are enrolled in the class.");
        return "redirect:/customer";
    }

    @PostMapping("/classes/{classId}/leave")
    public String leave(@PathVariable String classId, HttpSession session, RedirectAttributes ra) {
        classService.leave(memberId(session), classId);
        ra.addFlashAttribute("info", "You left the class.");
        return "redirect:/customer";
    }

    @PostMapping("/renew")
    public String renew(@RequestParam int months, HttpSession session, RedirectAttributes ra) {
        double price = memberService.renewalPrice(memberId(session), months);
        ra.addFlashAttribute("info", String.format(Locale.ROOT,
                "Renewal for %d month(s) costs %.2f som.", months, price));
        return "redirect:/customer";
    }

    @PostMapping("/requests")
    public String request(@RequestParam ServiceRequest.Type type, HttpSession session, RedirectAttributes ra) {
        ServiceRequest r = requestService.submit(memberId(session), type);
        ra.addFlashAttribute("info", "Request #" + r.getId() + " (" + r.getType() + ") was sent to the staff.");
        return "redirect:/customer";
    }

    private static String memberId(HttpSession session) {
        return (String) session.getAttribute(AuthInterceptor.MEMBER_ID);
    }
}
