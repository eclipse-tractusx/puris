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

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

import org.eclipse.tractusx.puris.backend.dataexchangeapproval.logic.service.ReportedDataExchangeApprovalService;
import org.eclipse.tractusx.puris.backend.dataexchangerequest.domain.repository.OwnDataExchangeRequestRepository;
import org.eclipse.tractusx.puris.backend.irs.IrsAdapterConfiguration;
import org.eclipse.tractusx.puris.backend.irs.domain.model.IrsChainOpeningRootGrant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Activates SCHEDULED grants once validFrom is reached and starts the IRS job for root grants whose root request was finalized
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class IrsGrantActivationScheduler {
    private final IrsAdapterConfiguration irsAdapterConfiguration;
	private final IrsChainOpeningRootGrantService rootGrantService;
	private final IrsChainOpeningPartnerGrantService partnerGrantService;
	private final IrsJobService irsJobService;
	private final OwnDataExchangeRequestRepository ownDataExchangeRequestRepository;
	private final ReportedDataExchangeApprovalService reportedDataExchangeApprovalService;

	@Scheduled(fixedDelayString = "${puris.irsadapter.queue.poll-interval-seconds:30}", timeUnit = TimeUnit.SECONDS)
	public void activateDueGrants() {
		if (!irsAdapterConfiguration.isIrsAdapterEnabled()) {
			return;
		}
		Instant now = Instant.now();
		partnerGrantService.activateDueGrants(now);

		for (IrsChainOpeningRootGrant grant : rootGrantService.activateDueGrants(now)) {
			if (!hasFinalizedRootApproval(grant)) {
				continue;
			}
			try {
				irsJobService.createAndSendForRootGrant(grant.getUuid());
			} catch (IllegalArgumentException | NoSuchElementException e) {
				log.error("Failed to start IRS job for activated root grant for globalAssetId {}, sourceDisruptionId {}", grant.getGlobalAssetId(), grant.getSourceDisruptionId(), e);
			}
		}
	}

	boolean hasFinalizedRootApproval(IrsChainOpeningRootGrant grant) {
		return grant.getReportedNotifications().stream()
			.flatMap(notification -> ownDataExchangeRequestRepository.findAllByNotification_Uuid(notification.getUuid()).stream())
			.filter(request -> request.getRelatedDataExchangeRequest() == null)
			.map(request -> reportedDataExchangeApprovalService.findByDataExchangeRequest_Uuid(request.getUuid()))
			.anyMatch(approval -> approval != null && approval.isFinalized());
	}
}
