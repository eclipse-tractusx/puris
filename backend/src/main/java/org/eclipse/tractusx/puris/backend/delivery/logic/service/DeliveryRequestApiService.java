/*
 * Copyright (c) 2024 Volkswagen AG
 * Copyright (c) 2024 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.eclipse.tractusx.puris.backend.delivery.logic.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.tractusx.puris.backend.common.edc.domain.model.AssetType;
import org.eclipse.tractusx.puris.backend.common.edc.logic.service.EdcAdapterService;
import org.eclipse.tractusx.puris.backend.common.util.DataExchangeWindowService;
import org.eclipse.tractusx.puris.backend.delivery.domain.model.Delivery;
import org.eclipse.tractusx.puris.backend.delivery.domain.model.DeliveryResponsibilityEnumeration;
import org.eclipse.tractusx.puris.backend.delivery.domain.model.OwnDelivery;
import org.eclipse.tractusx.puris.backend.delivery.domain.model.ReportedDelivery;
import org.eclipse.tractusx.puris.backend.delivery.logic.adapter.DeliveryInformationSammMapper;
import org.eclipse.tractusx.puris.backend.delivery.logic.dto.anonymizeddeliverysamm.DeliveryInformationAnonymized;
import org.eclipse.tractusx.puris.backend.delivery.logic.dto.deliverysamm.DeliveryInformation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.RefreshError;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.RefreshResult;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.eclipse.tractusx.puris.backend.common.domain.model.DataExchangeWindow;
import org.eclipse.tractusx.puris.backend.common.domain.model.DirectionEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Service
@Slf4j
/**
 * This class is a Service that handles requests for Delivery Information
 */
public class DeliveryRequestApiService {
    @Autowired
    private PartnerService partnerService;
    @Autowired
    private MaterialService materialService;
    @Autowired
    private MaterialPartnerRelationService mprService;
    @Autowired
    private OwnDeliveryService ownDeliveryService;
    @Autowired
    private ReportedDeliveryService reportedDeliveryService;
    @Autowired
    private EdcAdapterService edcAdapterService;
    @Autowired
    private DeliveryInformationSammMapper sammMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private DataExchangeWindowService dataExchangeWindowService;

    public DeliveryInformation handleDeliverySubmodelRequest(String bpnl, String materialNumberCx) {
        Partner partner = partnerService.findByBpnl(bpnl);
        if (partner == null) {
            log.error("Unknown Partner BPNL " + bpnl);
            return null;
        }

        MaterialPartnerRelation mpr = identifyMprByPartnerAndCxNumber(partner, materialNumberCx);
        if (mpr == null) {
            log.error(
                "No material partner relation for BPNL '{}' and material global asset id '{}'. Abort answering delivery request.",
                partner.getBpnl(),
                materialNumberCx
            );
            return null;
        }
        List<OwnDelivery> currentDeliveries = getAllCurrentDeliveriesByMprAndCxNumber(mpr, materialNumberCx);
        return sammMapper.ownDeliveryToSamm(currentDeliveries, partner, mpr.getMaterial());
    }

    public DeliveryInformationAnonymized handleDeliveryAnonymizedSubmodelRequest(String bpnl, String materialNumberCx, String contractAgreementId) {
        Partner partner = partnerService.findByBpnl(bpnl);
        if (partner == null) {
            log.error("Unknown Partner BPNL " + bpnl);
            return null;
        }
        MaterialPartnerRelation mpr = identifyMprByPartnerAndCxNumber(partner, materialNumberCx);
        if (mpr == null) {
            log.error(
                "No material partner relation for BPNL '{}' and material global asset id '{}'. Abort answering anonymized delivery request.",
                partner.getBpnl(),
                materialNumberCx
            );
            return null;
        }
        List<OwnDelivery> currentDeliveries = getAllCurrentDeliveriesByMprAndCxNumber(mpr, materialNumberCx);
        return sammMapper.ownDeliveryToAnonymizedSamm(currentDeliveries, partner, mpr.getMaterial(), contractAgreementId);
    }

    /**
     * Attempts to identify the corresponding MPR for a given pair of a partner and a materialNumberCx.
     * In case the materialNumberCx is found in a material the role of supplier is assumed and the corresponding MPR for the partner 
     * and material returned.
     * 
     * If a matching material is not found, an MPR with a partnerCxNumber matching the materialNumberCx is looked up. If this search 
     * is successful it is returned.
     * 
     * If the search for a fitting MPR is not successful, a PartTypeRetrievalTask is started in case the target MPR does not include the 
     * partnerCxNumber yet. After the Retrieval task finishes a new search is done.
     * 
     * The result of the search is returned whether it's successful or not.
     * 
     * @param partner           the partner requesting data
     * @param materialNumberCx  the materialNumberCx of the request
     * @return                  the corresponding MPR for the given partner and materialNunberCx or null if none could be identified
     */
    private MaterialPartnerRelation identifyMprByPartnerAndCxNumber(Partner partner, String materialNumberCx) {
        Material material = materialService.findByMaterialNumberCx(materialNumberCx);
        
        if (material != null) {
            return mprService.find(partner.getBpnl(), material.getOwnMaterialNumber());
        }
        MaterialPartnerRelation mpr = mprService.findByPartnerAndPartnerCXNumber(partner, materialNumberCx);
        if (mpr == null) {
            log.warn("Could not find " + materialNumberCx + " from partner " + partner.getBpnl());
            mprService.triggerPartTypeRetrievalTask(partner);
            mpr = mprService.findByPartnerAndPartnerCXNumber(partner, materialNumberCx);
        }
        return mpr;
    }

    private List<OwnDelivery> getAllCurrentDeliveriesByMprAndCxNumber(MaterialPartnerRelation mpr, String materialNumberCx) {
        Material material = mpr.getMaterial();
        Partner partner = mpr.getPartner();
        boolean partnerIsCustomer = material.getMaterialNumberCx().equals(materialNumberCx);
        if ((partnerIsCustomer && !mpr.isPartnerBuysMaterial()) ||
            (!partnerIsCustomer && !mpr.isPartnerSuppliesMaterial())
        ) {
            // only send an answer if partner is registered as supplier
            log.warn(
                "Partner acts as role '{}' but tried to access data for material number cx '{}' for the " +
                    "opposite role '{}'. Returning no data at all.",
                partnerIsCustomer ? "Customer" : "Supplier",
                materialNumberCx,
                partnerIsCustomer ? "Supplier" : "Customer"
            );
            return null;
        }

        var window = dataExchangeWindowService.getCurrentWindow();
        List<OwnDelivery> currentDeliveries = ownDeliveryService.findAllByFilters(
            Optional.of(material.getOwnMaterialNumber()),
            Optional.empty(),
            Optional.of(partner.getBpnl()),
            Optional.empty(),
            Optional.empty()).stream()
            .filter(demand -> isInExchangeWindow(demand, window))
            .toList();

        log.debug(
            "Found '{}' deliveries for material number cx '{}' for partner with bpnl '{}' asking in role '{}'.",
            currentDeliveries.size(),
            materialNumberCx,
            partner.getBpnl(),
            partnerIsCustomer ? "Customer" : "Supplier"
        );
        return currentDeliveries;
    }

    public RefreshResult doReportedDeliveryRequest(Partner partner, Material material) {
        List<RefreshError> errors = new ArrayList<>();
        try {
            var mpr = mprService.find(material, partner);
            if (mpr.getPartnerCXNumber() == null) {
                mprService.triggerPartTypeRetrievalTask(partner);
                mpr = mprService.find(material, partner);
            }
            var direction = material.isMaterialFlag() ? DirectionEnum.OUTBOUND : DirectionEnum.INBOUND;
            var data = edcAdapterService.doSubmodelRequest(AssetType.DELIVERY_SUBMODEL, mpr, direction, 1);
            var samm = objectMapper.treeToValue(data, DeliveryInformation.class);
            var window = dataExchangeWindowService.getCurrentWindow();
            var deliveries = filterToExchangeWindow(sammMapper.sammToReportedDeliveries(samm, partner), window, partner, material);
            for (var delivery : deliveries) {
                var deliveryPartner = delivery.getPartner();
                var deliveryMaterial = delivery.getMaterial();
                if (!partner.equals(deliveryPartner) || !material.equals(deliveryMaterial)) {
                    errors.add(new RefreshError(List.of("Received inconsistent data: partner or material mismatch (expected bpnl=%s, ownMaterialNumber=%s; received bpnl=%s, ownMaterialNumber=%s)".formatted(
                        partner.getBpnl(),
                        material.getOwnMaterialNumber(),
                        deliveryPartner.getBpnl(),
                        deliveryMaterial.getOwnMaterialNumber()
                    ))));
                    continue;
                }

                List<String> validationErrors = reportedDeliveryService.validateWithDetails(delivery);
                if (!validationErrors.isEmpty()) {
                    errors.add(new RefreshError(validationErrors));
                }
            }

            if (!errors.isEmpty()) {
                log.warn("Validation errors found for ReportedDelivery request from partner {} for material {}: {}", 
                        partner.getBpnl(), material.getOwnMaterialNumber(), errors);
                return new RefreshResult("Validation failed for reported deliveries", errors);
            }
   
            // replace data within the exchange window only, older reported data is kept
            var oldDeliveries = reportedDeliveryService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.empty(), Optional.of(partner.getBpnl()), Optional.empty(), Optional.empty())
                .stream()
                .filter(delivery -> isInExchangeWindow(delivery, window))
                .toList();
            for (var oldDelivery : oldDeliveries) {
                reportedDeliveryService.delete(oldDelivery.getUuid());
            }
            for (var newDelivery : deliveries) {
                reportedDeliveryService.create(newDelivery);
            }
            log.info("Successfully updated ReportedDelivery for {} and partner {}", 
                        material.getOwnMaterialNumber(), partner.getBpnl());
            materialService.updateTimestamp(material.getOwnMaterialNumber());
            return new RefreshResult("Successfully processed all reported deliveries", errors);
        } catch (Exception e) {
            log.error("Error in Reported Deliveries Request for " + material.getOwnMaterialNumber() + " and partner " + partner.getBpnl(), e);
            errors.add(new RefreshError(List.of("System error: " + e.getMessage())));
            return new RefreshResult("System error occurred during processing", errors);
        }
    }

    /**
     * filters OwnDelivery entities to be returned to a partner based on his role
     * <p>
     * Based on accuracy the following rules apply:
     * <li>use role derived from cx id and incoterm responsibility</li>
     * <li>use mpr role, if only one is present and no incoterms are given</li>
     *
     * @param partnerIsCustomer to use as role in combination with incoterms (derived from material number cx)
     * @param mpr               to check the supplies / orders relation in case of missing incoterms
     * @return Predicate<OwnDelivery> returning true if incoterms and role match or no incoterm but only one role on mpr is given, else false
     */
    public static Predicate<OwnDelivery> partnerRoleDirectionPredicate(boolean partnerIsCustomer, MaterialPartnerRelation mpr) {
        return delivery -> {
            // return all, if no incoterm is set but partner only acts in one role
            if (delivery.getIncoterm() == null) {
                // unlikely that we have a mpr without any role set but then we also don't return something
                if (mpr.isPartnerBuysMaterial() && mpr.isPartnerSuppliesMaterial()) {
                    return false;
                } else return mpr.isPartnerBuysMaterial() || mpr.isPartnerSuppliesMaterial();
            }

            // if we have incoterms set, filter more sophisticatedly based on responsbility of incoterms and role
            // derived from material number cx
            DeliveryResponsibilityEnumeration responsibility = delivery.getIncoterm().getResponsibility();
            if (partnerIsCustomer) {
                return responsibility == DeliveryResponsibilityEnumeration.SUPPLIER ||
                    responsibility == DeliveryResponsibilityEnumeration.PARTIAL;
            } else {
                return responsibility == DeliveryResponsibilityEnumeration.CUSTOMER ||
                    responsibility == DeliveryResponsibilityEnumeration.PARTIAL;
            }
        };
    }

    static boolean isInExchangeWindow(Delivery delivery, DataExchangeWindow window) {
        return window.overlaps(delivery.getDateOfDeparture(), delivery.getDateOfArrival());
    }

    private List<ReportedDelivery> filterToExchangeWindow(List<ReportedDelivery> received, DataExchangeWindow window, Partner partner, Material material) {
        var inWindow = received.stream().filter(delivery -> isInExchangeWindow(delivery, window)).toList();
        if (inWindow.size() < received.size()) {
            log.info("Ignoring {} received delivery outside of the data exchange window [{}, {}) from partner {} for material {}",
                received.size() - inWindow.size(), window.start(), window.end(), partner.getBpnl(), material.getOwnMaterialNumber());
        }
        return inWindow;
    }
}
