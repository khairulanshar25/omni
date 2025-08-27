package com.omnichannel.repository;

import com.omnichannel.model.entity.PendingRequest;
import com.omnichannel.model.entity.PendingRequest.RequestType;
import com.omnichannel.model.entity.PendingRequest.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PendingRequestRepository extends JpaRepository<PendingRequest, Long> {

    List<PendingRequest> findByMaker_Id(Long makerId);

    List<PendingRequest> findByRequestType(RequestType requestType);

    List<PendingRequest> findByStatus(RequestStatus status);

    List<PendingRequest> findByMaker_IdAndStatus(Long makerId, RequestStatus status);

    List<PendingRequest> findByRequestTypeAndStatus(RequestType requestType, RequestStatus status);

    Optional<PendingRequest> findByRequestIdAndStatus(String requestId, RequestStatus status);

    @Query("SELECT pr FROM PendingRequest pr WHERE pr.status = 'PENDING' ORDER BY pr.createdAt ASC")
    List<PendingRequest> findPendingRequestsOrderedByDate();

    @Query("SELECT pr FROM PendingRequest pr WHERE pr.status = 'PENDING' AND pr.requestType = :requestType ORDER BY pr.createdAt ASC")
    List<PendingRequest> findPendingRequestsByType(@Param("requestType") RequestType requestType);

    @Query("SELECT pr FROM PendingRequest pr WHERE pr.status = 'PENDING' AND pr.createdAt < :expiryTime")
    List<PendingRequest> findExpiredPendingRequests(@Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT pr FROM PendingRequest pr WHERE pr.maker.id = :userId AND pr.status IN ('PENDING', 'PARTIALLY_APPROVED') ORDER BY pr.createdAt DESC")
    List<PendingRequest> findActiveRequestsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(pr) FROM PendingRequest pr WHERE pr.status = 'PENDING'")
    Long countPendingRequests();

    @Query("SELECT COUNT(pr) FROM PendingRequest pr WHERE pr.maker.id = :userId AND pr.status = 'PENDING'")
    Long countPendingRequestsByUserId(@Param("userId") Long userId);

    @Query("SELECT pr FROM PendingRequest pr WHERE pr.entityId = :entityId AND pr.entityType = :entityType AND pr.status = 'PENDING'")
    List<PendingRequest> findPendingRequestsForEntity(@Param("entityId") String entityId,
            @Param("entityType") String entityType);
}