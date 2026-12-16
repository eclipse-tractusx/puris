/*
Copyright (c) 2024 Volkswagen AG
Copyright (c) 2024 Contributors to the Eclipse Foundation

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

SPDX-License-Identifier: Apache-2.0
*/

package org.eclipse.tractusx.puris.backend.demandandcapacitynotification.logic.service;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.OwnDemandAndCapacityNotification;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.ReportedDemandAndCapacityNotification;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.StatusEnumeration;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.repository.OwnDemandAndCapacityNotificationRepository;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.repository.ReportedDemandAndCapacityNotificationRepository;
import org.eclipse.tractusx.puris.backend.irs.logic.service.IrsChainOpeningPartnerGrantService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OwnDemandAndCapacityNotificationService extends DemandAndCapacityNotificationService<OwnDemandAndCapacityNotification, OwnDemandAndCapacityNotificationRepository>{
    /*
     * Uses the repository directly (not ReportedDemandAndCapacityNotificationService) to avoid a
     * circular bean dependency: ReportedDemandAndCapacityNotificationService depends on
     * IrsChainOpeningPartnerGrantService, which depends on this class.
     */
    @Autowired
    private ReportedDemandAndCapacityNotificationRepository reportedNotificationRepository;

    private final IrsChainOpeningPartnerGrantService irsChainOpeningGrantService;

    public OwnDemandAndCapacityNotificationService(OwnDemandAndCapacityNotificationRepository ownNotificationRepository, PartnerService partnerService,
            MaterialPartnerRelationService mpr, IrsChainOpeningPartnerGrantService irsChainOpeningGrantService) {
        super(ownNotificationRepository, partnerService, mpr);
        this.irsChainOpeningGrantService = irsChainOpeningGrantService;
    }

    @Override
    protected void afterUpdate(OwnDemandAndCapacityNotification previous, OwnDemandAndCapacityNotification updated) {
        irsChainOpeningGrantService.onOwnNotificationUpdated(previous, updated);
    }

    public List<OwnDemandAndCapacityNotification>  findAllByPartnerBpnl(String bpnl) {
        return repository.findAll().stream().filter(notification -> notification.getPartner().getBpnl().equals(bpnl)).toList();
    }

    public List<OwnDemandAndCapacityNotification> findBySourceDisruptionIdAndPartnerBpnl(UUID sourceDisruptionId, String bpnl) {
        return repository.findBySourceDisruptionIdAndPartnerBpnl(sourceDisruptionId, bpnl);
    }

    @Override
    public boolean validate(OwnDemandAndCapacityNotification notification) {
        return notification.getPartner() != null &&
                notification.getLeadingRootCause() != null &&
                notification.getEffect() != null &&
                notification.getStatus() != null &&
                (notification.getUuid() == null || notification.getSourceDisruptionId() != null) &&
                (
                    (
                        notification.getStatus() == StatusEnumeration.OPEN &&
                        notification.getResolvingMeasureDescription() == null &&
                        notification.getText() != null && !notification.getText().isBlank()
                     ) || 
                    (
                        notification.getStatus() == StatusEnumeration.RESOLVED &&
                        notification.getResolvingMeasureDescription() != null &&
                        (
                            notification.getAffectedSitesRecipient() == null ||
                            notification.getAffectedSitesRecipient().isEmpty()
                        ) &&
                        (
                            notification.getAffectedSitesSender() == null ||
                            notification.getAffectedSitesSender().isEmpty()
                        ) &&
                        (
                            notification.getMaterials() == null ||
                            notification.getMaterials().isEmpty()
                        )
                    )
                ) &&
                notification.getStartDateOfEffect() != null &&
                validateRelatedNotifications(notification) &&
                validateMaterials(notification) &&
                validateSites(notification);
    }

    public boolean validateRelatedNotifications(OwnDemandAndCapacityNotification notification) {
        if (notification.getRelatedNotificationIds() == null || notification.getRelatedNotificationIds().isEmpty()) {
            return true;
        }
        for (var relatedNotificationId : notification.getRelatedNotificationIds()) {
            ReportedDemandAndCapacityNotification relatedNotification = reportedNotificationRepository.findByNotificationId(relatedNotificationId).orElse(null);
            if (relatedNotification == null) {
                return false;
            }
            if (relatedNotification.getPartner().equals(notification.getPartner())) {
                return false;
            }
            if (!relatedNotification.getEffect().equals(notification.getEffect())) {
                return false;
            }
            if (!relatedNotification.getLeadingRootCause().equals(notification.getLeadingRootCause())) {
                return false;
            }
            if (!relatedNotification.getSourceDisruptionId().equals(notification.getSourceDisruptionId())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks that every affected material is related to the partner in the direction the effect requires:
     * capacity effects concern materials the partner buys from us (outbound),
     * demand effects concern materials the partner supplies to us (inbound).
     *
     * @param notification the own notification to validate
     * @return true if there are no affected materials or all of them match the effect's direction
     */
    public boolean validateMaterials(OwnDemandAndCapacityNotification notification) {
        if (notification.getMaterials() == null || notification.getMaterials().isEmpty()) {
            return true;
        }
        if (notification.getEffect() == null) {
            return false;
        }
        Predicate<MaterialPartnerRelation> matchesEffect = switch (notification.getEffect()) {
            case CAPACITY_REDUCTION, CAPACITY_INCREASE -> MaterialPartnerRelation::isPartnerBuysMaterial;
            case DEMAND_REDUCTION, DEMAND_INCREASE -> MaterialPartnerRelation::isPartnerSuppliesMaterial;
        };
        return notification.getMaterials().stream().allMatch(material -> {
            MaterialPartnerRelation mpr = mprService.find(material, notification.getPartner());
            return mpr != null && matchesEffect.test(mpr);
        });
    }

    public boolean validateSites(OwnDemandAndCapacityNotification notification) {
        return (
            notification.getAffectedSitesRecipient() == null ||
            notification.getAffectedSitesRecipient().isEmpty() ||
            notification.getAffectedSitesRecipient().stream().allMatch(site -> notification.getPartner().getSites().contains(site))
        ) && (
            notification.getAffectedSitesSender() == null ||
            notification.getAffectedSitesSender().isEmpty() ||
            notification.getAffectedSitesSender().stream().allMatch(site -> partnerService.getOwnPartnerEntity().getSites().contains(site))
        );
    }
}
