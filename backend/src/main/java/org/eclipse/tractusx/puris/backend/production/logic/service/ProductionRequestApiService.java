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

package org.eclipse.tractusx.puris.backend.production.logic.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.tractusx.puris.backend.common.edc.domain.model.AssetType;
import org.eclipse.tractusx.puris.backend.common.edc.logic.service.EdcAdapterService;
import org.eclipse.tractusx.puris.backend.common.util.DataExchangeWindowService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.RefreshError;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.RefreshResult;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.eclipse.tractusx.puris.backend.production.domain.model.OwnProduction;
import org.eclipse.tractusx.puris.backend.production.domain.model.Production;
import org.eclipse.tractusx.puris.backend.production.domain.model.ReportedProduction;
import org.eclipse.tractusx.puris.backend.production.logic.adapter.PlannedProductionSammMapper;
import org.eclipse.tractusx.puris.backend.production.logic.dto.anonymizedplannedproductionsamm.PlannedProductionOutputAnonymized;
import org.eclipse.tractusx.puris.backend.production.logic.dto.plannedproductionsamm.PlannedProductionOutput;
import org.eclipse.tractusx.puris.backend.common.domain.model.DataExchangeWindow;
import org.eclipse.tractusx.puris.backend.common.domain.model.DirectionEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
/**
 * This class is a Service that handles requests for Planned Production Output
 */
public class ProductionRequestApiService {
    @Autowired
    private PartnerService partnerService;
    @Autowired
    private MaterialService materialService;
    @Autowired
    private MaterialPartnerRelationService mprService;
    @Autowired
    private OwnProductionService ownProductionService;
    @Autowired
    private ReportedProductionService reportedProductionService;
    @Autowired
    private EdcAdapterService edcAdapterService;
    @Autowired
    private PlannedProductionSammMapper sammMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private DataExchangeWindowService dataExchangeWindowService;

    public PlannedProductionOutput handleProductionSubmodelRequest(String bpnl, String materialNumberCx) {
        Partner partner = partnerService.findByBpnl(bpnl);
        if (partner == null) {
            return null;
        }
        Material material = materialService.findByMaterialNumberCx(materialNumberCx);
        if (material == null) {
            return null;
        }
        if (!mprService.find(material, partner).isPartnerBuysMaterial()) {
            // only send an answer if partner is registered as customer
            return null;
        }
        var currentProduction = findOwnProductionsInExchangeWindow(material, partner);
        return sammMapper.ownProductionToSamm(currentProduction, partner, material);
    }

    public PlannedProductionOutputAnonymized handleProductionAnonymizedSubmodelRequest(String bpnl, String materialNumberCx, String contractAgreementId) {
        Partner partner = partnerService.findByBpnl(bpnl);
        if (partner == null) {
            log.error("Unknown Partner with BPNL {}", bpnl);
            return null;
        }
        Material material = materialService.findByMaterialNumberCx(materialNumberCx);
        if (material == null) {
            log.error("Unknown Material with Material Number CX {}", materialNumberCx);
            return null;
        }
        if (!mprService.find(material, partner).isPartnerBuysMaterial()) {
            // only send an answer if partner is registered as customer
            log.error("Partner with BPNL {} is not registered as customer for material {}", bpnl, materialNumberCx);
            return null;
        }
        List<OwnProduction> currentProduction = findOwnProductionsInExchangeWindow(material, partner);
        return sammMapper.ownProductionToAnonymizedSamm(currentProduction, partner, material, contractAgreementId);
    }

    public RefreshResult doReportedProductionRequest(Partner partner, Material material) {
        List<RefreshError> errors = new ArrayList<>();
        try {
            var mpr = mprService.find(material, partner);
            var data = edcAdapterService.doSubmodelRequest(AssetType.PRODUCTION_SUBMODEL, mpr, DirectionEnum.OUTBOUND, 1);
            var samm = objectMapper.treeToValue(data, PlannedProductionOutput.class);
            var window = dataExchangeWindowService.getCurrentWindow();
            var productions = filterToExchangeWindow(sammMapper.sammToReportedProduction(samm, partner), window, partner, material);
            for (var production : productions) {
                var productionPartner = production.getPartner();
                var productionMaterial = production.getMaterial();
                if (!partner.equals(productionPartner) || !material.equals(productionMaterial)) {
                    errors.add(new RefreshError(List.of("Received inconsistent data: partner or material mismatch (expected bpnl=%s, ownMaterialNumber=%s; received bpnl=%s, ownMaterialNumber=%s)".formatted(
                        partner.getBpnl(),
                        material.getOwnMaterialNumber(),
                        productionPartner.getBpnl(),
                        productionMaterial.getOwnMaterialNumber()
                    ))));
                    continue;
                }

                List<String> validationErrors = reportedProductionService.validateWithDetails(production);
                if (!validationErrors.isEmpty()) {
                    errors.add(new RefreshError(validationErrors));
                }
            }

            if (!errors.isEmpty()) {
                log.warn("Validation errors found for ReportedProduction request from partner {} for material {}: {}", 
                        partner.getBpnl(), material.getOwnMaterialNumber(), errors);
                return new RefreshResult("Validation failed for reported productions", errors);
            }
   
            // delete older data:
            // replace data within the exchange window only, older reported data is kept
            var oldProductions = reportedProductionService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(partner.getBpnl()), Optional.empty(), Optional.empty())
                .stream()
                .filter(production -> isInExchangeWindow(production, window))
                .toList();
            for (var oldProduction : oldProductions) {
                reportedProductionService.delete(oldProduction.getUuid());
            }
            for (var newProduction : productions) {
                reportedProductionService.create(newProduction);
            }
            log.info("Successfully updated ReportedProduction for {} and partner {}", 
                        material.getOwnMaterialNumber(), partner.getBpnl());
            materialService.updateTimestamp(material.getOwnMaterialNumber());
            return new RefreshResult("Successfully processed all reported productions", errors);
        } catch (Exception e) {
            log.error("Error in ReportedProductionRequest for " + material.getOwnMaterialNumber() + " and partner " + partner.getBpnl(), e);
            errors.add(new RefreshError(List.of("System error: " + e.getMessage())));
            return new RefreshResult("System error occurred during processing", errors);
        }
    }

    static boolean isInExchangeWindow(Production production, DataExchangeWindow window) {
        return window.contains(production.getEstimatedTimeOfCompletion());
    }

    private List<ReportedProduction> filterToExchangeWindow(List<ReportedProduction> received, DataExchangeWindow window, Partner partner, Material material) {
        var inWindow = received.stream().filter(production -> isInExchangeWindow(production, window)).toList();
        if (inWindow.size() < received.size()) {
            log.info("Ignoring {} received production(s) outside of the data exchange window [{}, {}) from partner {} for material {}",
                received.size() - inWindow.size(), window.start(), window.end(), partner.getBpnl(), material.getOwnMaterialNumber());
        }
        return inWindow;
    }

    private List<OwnProduction> findOwnProductionsInExchangeWindow(Material material, Partner partner) {
        var window = dataExchangeWindowService.getCurrentWindow();
        return ownProductionService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(partner.getBpnl()), Optional.empty(), Optional.empty())
            .stream()
            .filter(production -> isInExchangeWindow(production, window))
            .toList();
    }
}
