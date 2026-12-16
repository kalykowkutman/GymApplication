package kg.alatoo.gym.web;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.MembershipType;
import kg.alatoo.gym.service.MemberService;
import kg.alatoo.gym.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Read-only JSON API (handy for testing with a browser or Invoke-RestMethod). */
@RestController
@RequestMapping("/api")
public class MemberRestController {
    private final MemberService memberService;
    private final ReportService reportService;

    public MemberRestController(MemberService memberService, ReportService reportService) {
        this.memberService = memberService;
        this.reportService = reportService;
    }

    @GetMapping("/members")
    public List<FitnessMember> members(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) MembershipType type,
                                       @RequestParam(required = false) String sort) {
        return memberService.search(q, type, sort);
    }

    @GetMapping("/members/{id}")
    public FitnessMember member(@PathVariable String id) {
        return memberService.get(id);
    }

    @GetMapping("/report")
    public ReportService.Report report() {
        return reportService.build();
    }
}
