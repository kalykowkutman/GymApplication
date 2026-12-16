package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.ServiceRequest;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository {
    ServiceRequest insert(String memberId, ServiceRequest.Type type);
    void updateStatus(long id, ServiceRequest.Status status);
    /** The NEW request that must be served first: lowest priority number, then oldest. */
    Optional<ServiceRequest> findNextPending();
    List<ServiceRequest> findPending();
    List<ServiceRequest> findProcessed();
    List<ServiceRequest> findByMember(String memberId);
    int countByStatus(ServiceRequest.Status status);
}
