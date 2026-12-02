/*
Copyright (c) 2026 Volkswagen AG

See the NOTICE file(s) distributed with this work for additional
information regarding copyright ownership.

This program and the accompanying materials are made available under the
terms of the Apache License, Version 2.0 which is available at
https://www.apache.org/licenses/LICENSE-2.0.

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations
under the License.

AI-Disclosure: This file was largely AI-generated. The AI-generated portions are made
available under CC0-1.0 and not subject to the project's licence.
The human contributor has reviewed and verified that the code is correct.

SPDX-License-Identifier: Apache-2.0
Assisted-by: Claude Code Opus 5.5
*/
package org.eclipse.tractusx.puris.backend.irs.logic.service;

import org.eclipse.tractusx.puris.backend.dataexchangeapproval.domain.model.ReportedDataExchangeApproval;
import org.eclipse.tractusx.puris.backend.dataexchangeapproval.logic.service.ReportedDataExchangeApprovalService;
import org.eclipse.tractusx.puris.backend.dataexchangerequest.domain.model.OwnDataExchangeRequest;
import org.eclipse.tractusx.puris.backend.dataexchangerequest.domain.model.ReportedDataExchangeRequest;
import org.eclipse.tractusx.puris.backend.dataexchangerequest.domain.repository.OwnDataExchangeRequestRepository;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.ReportedDemandAndCapacityNotification;
import org.eclipse.tractusx.puris.backend.irs.IrsAdapterConfiguration;
import org.eclipse.tractusx.puris.backend.irs.domain.model.IrsChainOpeningRootGrant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IrsGrantActivationSchedulerTest {

    @Mock
    private IrsAdapterConfiguration irsAdapterConfiguration;

    @Mock
    private IrsChainOpeningRootGrantService rootGrantService;

    @Mock
    private IrsChainOpeningPartnerGrantService partnerGrantService;

    @Mock
    private IrsJobService irsJobService;

    @Mock
    private OwnDataExchangeRequestRepository ownDataExchangeRequestRepository;

    @Mock
    private ReportedDataExchangeApprovalService reportedDataExchangeApprovalService;

    @InjectMocks
    private IrsGrantActivationScheduler scheduler;

    @BeforeEach
    void setUp() {
        lenient().when(irsAdapterConfiguration.isIrsAdapterEnabled()).thenReturn(true);
    }

    private ReportedDemandAndCapacityNotification notification() {
        ReportedDemandAndCapacityNotification notification = new ReportedDemandAndCapacityNotification();
        notification.setUuid(UUID.randomUUID());
        return notification;
    }

    private IrsChainOpeningRootGrant rootGrant(ReportedDemandAndCapacityNotification notification) {
        return IrsChainOpeningRootGrant.builder()
            .uuid(UUID.randomUUID())
            .reportedNotifications(new HashSet<>(Set.of(notification)))
            .build();
    }

    private OwnDataExchangeRequest ownRequest(ReportedDemandAndCapacityNotification notification, boolean forwarded) {
        OwnDataExchangeRequest request = new OwnDataExchangeRequest();
        request.setUuid(UUID.randomUUID());
        request.setNotification(notification);
        request.setRelatedDataExchangeRequest(forwarded ? new ReportedDataExchangeRequest() : null);
        return request;
    }

    private ReportedDataExchangeApproval approval(OwnDataExchangeRequest request, boolean finalized) {
        ReportedDataExchangeApproval approval = new ReportedDataExchangeApproval();
        approval.setDataExchangeRequest(request);
        approval.setFinalized(finalized);
        return approval;
    }

    private IrsChainOpeningRootGrant activatedGrantWithRequest(boolean forwarded, Boolean finalized) {
        ReportedDemandAndCapacityNotification notification = notification();
        IrsChainOpeningRootGrant grant = rootGrant(notification);
        OwnDataExchangeRequest request = ownRequest(notification, forwarded);
        when(ownDataExchangeRequestRepository.findAllByNotification_Uuid(notification.getUuid())).thenReturn(List.of(request));
        if (finalized != null) {
            when(reportedDataExchangeApprovalService.findByDataExchangeRequest_Uuid(request.getUuid()))
                .thenReturn(approval(request, finalized));
        }
        return grant;
    }

    @Test
    void activateDueGrants_ActivatesPartnerAndRootGrants() {
        when(rootGrantService.activateDueGrants(any())).thenReturn(List.of());

        scheduler.activateDueGrants();

        verify(partnerGrantService).activateDueGrants(any());
        verify(rootGrantService).activateDueGrants(any());
        verifyNoInteractions(irsJobService);
    }

    @Test
    void activateDueGrants_WhenRootApprovalFinalized_StartsJob() {
        IrsChainOpeningRootGrant grant = activatedGrantWithRequest(false, true);
        when(rootGrantService.activateDueGrants(any())).thenReturn(List.of(grant));

        scheduler.activateDueGrants();

        verify(irsJobService).createAndSendForRootGrant(grant.getUuid());
    }

    @Test
    void activateDueGrants_WhenRootApprovalNotFinalized_DoesNotStartJob() {
        IrsChainOpeningRootGrant grant = activatedGrantWithRequest(false, false);
        when(rootGrantService.activateDueGrants(any())).thenReturn(List.of(grant));

        scheduler.activateDueGrants();

        verify(irsJobService, never()).createAndSendForRootGrant(any());
    }

    @Test
    void activateDueGrants_WhenNoApprovalYet_DoesNotStartJob() {
        ReportedDemandAndCapacityNotification notification = notification();
        IrsChainOpeningRootGrant grant = rootGrant(notification);
        OwnDataExchangeRequest request = ownRequest(notification, false);
        when(ownDataExchangeRequestRepository.findAllByNotification_Uuid(notification.getUuid())).thenReturn(List.of(request));
        when(reportedDataExchangeApprovalService.findByDataExchangeRequest_Uuid(request.getUuid())).thenReturn(null);
        when(rootGrantService.activateDueGrants(any())).thenReturn(List.of(grant));

        scheduler.activateDueGrants();

        verify(irsJobService, never()).createAndSendForRootGrant(any());
    }

    @Test
    void activateDueGrants_WhenJobCreationFails_ContinuesWithNextGrant() {
        IrsChainOpeningRootGrant failing = activatedGrantWithRequest(false, true);
        IrsChainOpeningRootGrant succeeding = activatedGrantWithRequest(false, true);
        when(rootGrantService.activateDueGrants(any())).thenReturn(List.of(failing, succeeding));
        when(irsJobService.createAndSendForRootGrant(failing.getUuid())).thenThrow(new IllegalArgumentException("not eligible"));

        scheduler.activateDueGrants();

        verify(irsJobService).createAndSendForRootGrant(succeeding.getUuid());
    }
}
