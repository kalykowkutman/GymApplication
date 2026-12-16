package kg.alatoo.gym.service;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.PremiumMember;
import kg.alatoo.gym.domain.ServiceRequest;
import kg.alatoo.gym.exception.EntityNotFoundException;
import kg.alatoo.gym.repository.MemberRepository;
import kg.alatoo.gym.repository.ServiceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Priority queue of member requests: Premium first, then Corporate, Standard/Student, Basic; older first. */
@Service
@Transactional
public class ServiceRequestService {
    private final ServiceRequestRepository requests;
    private final MemberRepository members;

    public ServiceRequestService(ServiceRequestRepository requests, MemberRepository members) {
        this.requests = requests;
        this.members = members;
    }

    public ServiceRequest submit(String memberId, ServiceRequest.Type type) {
        if (type == null) throw new IllegalArgumentException("Request type is required");
        if (!members.existsById(memberId)) throw new EntityNotFoundException("Member " + memberId + " not found");
        return requests.insert(memberId, type);
    }

    /** Serves the request with the highest priority. A personal session needs a Premium member with a free session. */
    public Optional<ServiceRequest> processNext() {
        Optional<ServiceRequest> next = requests.findNextPending();
        next.ifPresent(r -> {
            boolean ok = true;
            if (r.getType() == ServiceRequest.Type.PERSONAL_SESSION) {
                FitnessMember m = members.findById(r.getMemberId()).orElse(null);
                ok = m instanceof PremiumMember p && p.bookPersonalSession();
                if (ok) members.update(m);
            }
            r.setStatus(ok ? ServiceRequest.Status.DONE : ServiceRequest.Status.REJECTED);
            requests.updateStatus(r.getId(), r.getStatus());
        });
        return next;
    }

    @Transactional(readOnly = true)
    public List<ServiceRequest> pending() {
        return requests.findPending();
    }

    @Transactional(readOnly = true)
    public List<ServiceRequest> processed() {
        return requests.findProcessed();
    }
}
