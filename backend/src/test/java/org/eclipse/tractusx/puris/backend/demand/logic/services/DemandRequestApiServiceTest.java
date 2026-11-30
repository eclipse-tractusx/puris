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
package org.eclipse.tractusx.puris.backend.demand.logic.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.tractusx.puris.backend.common.edc.logic.service.EdcAdapterService;
import org.eclipse.tractusx.puris.backend.common.util.DataExchangeWindowService;
import org.eclipse.tractusx.puris.backend.demand.domain.model.DemandCategoryEnumeration;
import org.eclipse.tractusx.puris.backend.demand.domain.model.OwnDemand;
import org.eclipse.tractusx.puris.backend.demand.domain.model.ReportedDemand;
import org.eclipse.tractusx.puris.backend.demand.logic.adapter.ShortTermMaterialDemandSammMapper;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.PolicyProfileVersionEnumeration;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemandRequestApiServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);

    private static final String MATERIAL_NUMBER_CX = UUID.randomUUID().toString();
    private static final String PARTNER_MATERIAL_NUMBER_CX = UUID.randomUUID().toString();
    private static final String BPNL_SUPPLIER = "BPNL1234567890ZZ";

    @InjectMocks
    private DemandRequestApiService demandRequestApiService;

    @Mock
    private PartnerService partnerService;
    @Mock
    private MaterialPartnerRelationService mprService;
    @Mock
    private MaterialService materialService;
    @Mock
    private OwnDemandService ownDemandService;
    @Mock
    private ReportedDemandService reportedDemandService;
    @Mock
    private EdcAdapterService edcAdapterService;
    @Mock
    private ShortTermMaterialDemandSammMapper sammMapper;
    @Mock
    private ObjectMapper objectMapper;
    @Spy
    private DataExchangeWindowService dataExchangeWindowService = new DataExchangeWindowService(4, CLOCK);

    private Partner supplier;
    private Material material;
    private MaterialPartnerRelation mpr;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        supplier = new Partner("Test Supplier", "http://some-edc.com", BPNL_SUPPLIER, "BPNS1234567890ZZ",
            "Site Name", "BPNA1234567890AA", "Street 10", "40468 Testdorf", "DE",
            PolicyProfileVersionEnumeration.POLICY_PROFILE_2509);
        supplier.setUuid(UUID.randomUUID());
        material = new Material(true, false, "Own-Mnr", MATERIAL_NUMBER_CX, "Test Material", new Date());
        mpr = new MaterialPartnerRelation(material, supplier, "Partner-Mnr", true, false);
        mpr.setPartnerCXNumber(PARTNER_MATERIAL_NUMBER_CX);
    }

    @Test
    void handleDemandSubmodelRequest_onlyReturnsOwnDemandsWithinWindow() {
        var past = ownDemand("2026-06-14T23:59:59Z");
        var today = ownDemand("2026-06-15T00:00:00Z");
        var inFourWeeks = ownDemand("2026-07-13T00:00:00Z");
        var beyondWindow = ownDemand("2026-07-14T00:00:00Z");

        when(partnerService.findByBpnl(BPNL_SUPPLIER)).thenReturn(supplier);
        when(mprService.findByPartnerAndPartnerCXNumber(supplier, PARTNER_MATERIAL_NUMBER_CX)).thenReturn(mpr);
        when(mprService.find(material, supplier)).thenReturn(mpr);
        when(ownDemandService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(BPNL_SUPPLIER), Optional.empty()))
            .thenReturn(List.of(past, today, inFourWeeks, beyondWindow));

        demandRequestApiService.handleDemandSubmodelRequest(BPNL_SUPPLIER, PARTNER_MATERIAL_NUMBER_CX);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<OwnDemand>> captor = ArgumentCaptor.forClass(List.class);
        verify(sammMapper).ownDemandToSamm(captor.capture(), eq(supplier), eq(material));
        assertEquals(List.of(today.getUuid(), inFourWeeks.getUuid()),
            captor.getValue().stream().map(OwnDemand::getUuid).toList());
    }

    @Test
    void doReportedDemandRequest_onlyReplacesReportedDemandsWithinWindow() {
        var oldPast = reportedDemand("2026-06-01T00:00:00Z");
        var oldYesterday = reportedDemand("2026-06-14T00:00:00Z");
        var oldToday = reportedDemand("2026-06-15T00:00:00Z");
        var oldInWindow = reportedDemand("2026-07-01T00:00:00Z");
        var newToday = reportedDemand("2026-06-15T00:00:00Z");
        var newInWindow = reportedDemand("2026-07-02T00:00:00Z");

        when(mprService.find(material, supplier)).thenReturn(mpr);
        when(edcAdapterService.doSubmodelRequest(any(), eq(mpr), any(), anyInt())).thenReturn(null);
        when(sammMapper.sammToReportedDemand(any(), eq(supplier))).thenReturn(List.of(newToday, newInWindow));
        when(reportedDemandService.findAllByFilters(Optional.of(material.getOwnMaterialNumber()), Optional.of(BPNL_SUPPLIER), Optional.empty()))
            .thenReturn(List.of(oldPast, oldYesterday, oldToday, oldInWindow));

        var result = demandRequestApiService.doReportedDemandRequest(supplier, material);

        assertTrue(result.getErrors().isEmpty());
        verify(reportedDemandService).delete(oldToday.getUuid());
        verify(reportedDemandService).delete(oldInWindow.getUuid());
        verify(reportedDemandService, never()).delete(oldPast.getUuid());
        verify(reportedDemandService, never()).delete(oldYesterday.getUuid());

        ArgumentCaptor<ReportedDemand> captor = ArgumentCaptor.forClass(ReportedDemand.class);
        verify(reportedDemandService, times(2)).create(captor.capture());
        assertEquals(List.of(newToday.getUuid(), newInWindow.getUuid()),
            captor.getAllValues().stream().map(ReportedDemand::getUuid).toList());
    }

    @Test
    void doReportedDemandRequest_ignoresReceivedDemandsOutsideWindow() {
        var receivedPast = reportedDemand("2026-06-10T00:00:00Z");
        var receivedInWindow = reportedDemand("2026-06-20T00:00:00Z");
        var receivedBeyondWindow = reportedDemand("2026-08-01T00:00:00Z");

        when(mprService.find(material, supplier)).thenReturn(mpr);
        when(sammMapper.sammToReportedDemand(any(), eq(supplier)))
            .thenReturn(List.of(receivedPast, receivedInWindow, receivedBeyondWindow));
        when(reportedDemandService.findAllByFilters(any(), any(), any())).thenReturn(List.of());

        var result = demandRequestApiService.doReportedDemandRequest(supplier, material);

        assertTrue(result.getErrors().isEmpty());
        ArgumentCaptor<ReportedDemand> captor = ArgumentCaptor.forClass(ReportedDemand.class);
        verify(reportedDemandService, times(1)).create(captor.capture());
        assertEquals(receivedInWindow.getUuid(), captor.getValue().getUuid());
    }

    private OwnDemand ownDemand(String day) {
        return OwnDemand.builder()
            .uuid(UUID.randomUUID())
            .partner(supplier)
            .material(material)
            .quantity(10)
            .day(Date.from(Instant.parse(day)))
            .demandCategoryCode(DemandCategoryEnumeration.DEMAND_DEFAULT)
            .build();
    }

    private ReportedDemand reportedDemand(String day) {
        return ReportedDemand.builder()
            .uuid(UUID.randomUUID())
            .partner(supplier)
            .material(material)
            .quantity(10)
            .day(Date.from(Instant.parse(day)))
            .demandCategoryCode(DemandCategoryEnumeration.DEMAND_DEFAULT)
            .build();
    }
}