/*
 * Copyright (c) 2026 Volkswagen AG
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
 * AI-Disclosure: This file was largely AI-generated. The AI-generated portions are made
 * available under CC0-1.0 and not subject to the project's licence.
 * The human contributor has reviewed and verified that the code is correct.
 *
 * SPDX-License-Identifier: Apache-2.0
 * Assisted-by: Claude Code Opus 5.5
 */
package org.eclipse.tractusx.puris.backend.production.logic.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.tractusx.puris.backend.common.edc.logic.service.EdcAdapterService;
import org.eclipse.tractusx.puris.backend.common.util.DataExchangeWindowService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.PolicyProfileVersionEnumeration;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.eclipse.tractusx.puris.backend.production.domain.model.OwnProduction;
import org.eclipse.tractusx.puris.backend.production.domain.model.ReportedProduction;
import org.eclipse.tractusx.puris.backend.production.logic.adapter.PlannedProductionSammMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductionRequestApiServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);

    private static final String MATERIAL_NUMBER_CX = UUID.randomUUID().toString();
    private static final String BPNL_CUSTOMER = "BPNL4444444444XX";
    private static final String BPNS_SUPPLIER = "BPNS1234567890ZZ";

    @InjectMocks
    private ProductionRequestApiService productionRequestApiService;

    @Mock
    private PartnerService partnerService;
    @Mock
    private MaterialService materialService;
    @Mock
    private MaterialPartnerRelationService mprService;
    @Mock
    private OwnProductionService ownProductionService;
    @Mock
    private ReportedProductionService reportedProductionService;
    @Mock
    private EdcAdapterService edcAdapterService;
    @Mock
    private PlannedProductionSammMapper sammMapper;
    @Mock
    private ObjectMapper objectMapper;
    @Spy
    private DataExchangeWindowService dataExchangeWindowService = new DataExchangeWindowService(4, CLOCK);

    private Partner partner;
    private Material material;
    private MaterialPartnerRelation mpr;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        partner = new Partner("Test Partner", "http://some-edc.com", BPNL_CUSTOMER, "BPNS4444444444XX",
            "Site Name", "BPNA4444444444AA", "Street 10", "40468 Testdorf", "DE",
            PolicyProfileVersionEnumeration.POLICY_PROFILE_2509);
        partner.setUuid(UUID.randomUUID());
        material = new Material(true, true, "Own-Mnr", MATERIAL_NUMBER_CX, "Test Material", new Date());
        // partner supplies and buys, so the mpr serves both provider and consumer test cases
        mpr = new MaterialPartnerRelation(material, partner, "Partner-Mnr", true, true);
    }

    @Test
    void handleProductionSubmodelRequest_onlyReturnsOwnProductionsWithinWindow() {
        var completed = ownProduction("2026-06-14T12:00:00Z");
        var today = ownProduction("2026-06-15T08:00:00Z");
        var lastDay = ownProduction("2026-07-13T23:00:00Z");
        var beyondWindow = ownProduction("2026-07-20T00:00:00Z");
        stubProviderLookups(List.of(completed, today, lastDay, beyondWindow));

        productionRequestApiService.handleProductionSubmodelRequest(BPNL_CUSTOMER, MATERIAL_NUMBER_CX);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<OwnProduction>> captor = ArgumentCaptor.forClass(List.class);
        verify(sammMapper).ownProductionToSamm(captor.capture(), eq(partner), eq(material));
        assertEquals(List.of(today.getUuid(), lastDay.getUuid()),
            captor.getValue().stream().map(OwnProduction::getUuid).toList());
    }

    @Test
    void handleProductionAnonymizedSubmodelRequest_onlyReturnsOwnProductionsWithinWindow() {
        var completed = ownProduction("2026-06-01T00:00:00Z");
        var inWindow = ownProduction("2026-06-20T00:00:00Z");
        var beyondWindow = ownProduction("2026-08-01T00:00:00Z");
        stubProviderLookups(List.of(completed, inWindow, beyondWindow));

        productionRequestApiService.handleProductionAnonymizedSubmodelRequest(BPNL_CUSTOMER, MATERIAL_NUMBER_CX, "contract-id");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<OwnProduction>> captor = ArgumentCaptor.forClass(List.class);
        verify(sammMapper).ownProductionToAnonymizedSamm(captor.capture(), eq(partner), eq(material), eq("contract-id"));
        assertEquals(List.of(inWindow.getUuid()),
            captor.getValue().stream().map(OwnProduction::getUuid).toList());
    }

    @Test
    void doReportedProductionRequest_onlyReplacesReportedProductionsWithinWindow() {
        var oldPast = reportedProduction("2026-06-14T12:00:00Z");
        var oldInWindow = reportedProduction("2026-06-16T00:00:00Z");
        var oldBeyondWindow = reportedProduction("2026-07-14T00:00:00Z");
        var newInWindow = reportedProduction("2026-06-17T00:00:00Z");
        var newPast = reportedProduction("2026-06-10T00:00:00Z");

        when(mprService.find(material, partner)).thenReturn(mpr);
        when(sammMapper.sammToReportedProduction(any(), eq(partner))).thenReturn(List.of(newInWindow, newPast));
        when(reportedProductionService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(BPNL_CUSTOMER), Optional.empty(), Optional.empty()))
            .thenReturn(List.of(oldPast, oldInWindow, oldBeyondWindow));

        var result = productionRequestApiService.doReportedProductionRequest(partner, material);

        assertTrue(result.getErrors().isEmpty());
        verify(reportedProductionService).delete(oldInWindow.getUuid());
        verify(reportedProductionService, never()).delete(oldPast.getUuid());
        // entries beyond the window can only exist from former exchanges, they are kept as well
        verify(reportedProductionService, never()).delete(oldBeyondWindow.getUuid());

        ArgumentCaptor<ReportedProduction> captor = ArgumentCaptor.forClass(ReportedProduction.class);
        verify(reportedProductionService, times(1)).create(captor.capture());
        assertEquals(newInWindow.getUuid(), captor.getValue().getUuid());
    }

    private void stubProviderLookups(List<OwnProduction> ownProductions) {
        when(partnerService.findByBpnl(BPNL_CUSTOMER)).thenReturn(partner);
        when(materialService.findByMaterialNumberCx(MATERIAL_NUMBER_CX)).thenReturn(material);
        when(mprService.find(material, partner)).thenReturn(mpr);
        when(ownProductionService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(BPNL_CUSTOMER), Optional.empty(), Optional.empty()))
            .thenReturn(ownProductions);
    }

    private OwnProduction ownProduction(String estimatedTimeOfCompletion) {
        return OwnProduction.builder()
            .uuid(UUID.randomUUID())
            .partner(partner)
            .material(material)
            .quantity(10)
            .productionSiteBpns(BPNS_SUPPLIER)
            .estimatedTimeOfCompletion(Date.from(Instant.parse(estimatedTimeOfCompletion)))
            .build();
    }

    private ReportedProduction reportedProduction(String estimatedTimeOfCompletion) {
        return ReportedProduction.builder()
            .uuid(UUID.randomUUID())
            .partner(partner)
            .material(material)
            .quantity(10)
            .productionSiteBpns(BPNS_SUPPLIER)
            .estimatedTimeOfCompletion(Date.from(Instant.parse(estimatedTimeOfCompletion)))
            .build();
    }
}
