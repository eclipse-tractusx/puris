/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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
package org.eclipse.tractusx.puris.backend.demandandcapacitynotification.logic.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.EffectEnumeration;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.model.OwnDemandAndCapacityNotification;
import org.eclipse.tractusx.puris.backend.demandandcapacitynotification.domain.repository.OwnDemandAndCapacityNotificationRepository;
import org.eclipse.tractusx.puris.backend.irs.logic.service.IrsChainOpeningPartnerGrantService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class OwnDemandAndCapacityNotificationServiceTest {

    @Mock
    private OwnDemandAndCapacityNotificationRepository repository;

    @Mock
    private PartnerService partnerService;

    @Mock
    private MaterialPartnerRelationService mprService;

    @Mock
    private IrsChainOpeningPartnerGrantService irsChainOpeningPartnerGrantService;

    private OwnDemandAndCapacityNotificationService service;

    private final Partner partner = new Partner();
    private final Material inboundMaterial = new Material(true, false, "MNR-IN", "cx-in", "Inbound", new Date());
    private final Material outboundMaterial = new Material(false, true, "MNR-OUT", "cx-out", "Outbound", new Date());
    private final Material unrelatedMaterial = new Material(true, true, "MNR-NONE", "cx-none", "Unrelated", new Date());

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new OwnDemandAndCapacityNotificationService(repository, partnerService, mprService, irsChainOpeningPartnerGrantService);
        when(mprService.find(inboundMaterial, partner))
            .thenReturn(new MaterialPartnerRelation(inboundMaterial, partner, "P-IN", true, false));
        when(mprService.find(outboundMaterial, partner))
            .thenReturn(new MaterialPartnerRelation(outboundMaterial, partner, "P-OUT", false, true));
    }

    @ParameterizedTest
    @EnumSource(value = EffectEnumeration.class, names = {"CAPACITY_REDUCTION", "CAPACITY_INCREASE"})
    void validateMaterials_capacityEffect_allowsOnlyMaterialsThePartnerBuys(EffectEnumeration effect) {
        assertTrue(service.validateMaterials(notification(effect, outboundMaterial)));
        assertFalse(service.validateMaterials(notification(effect, inboundMaterial)));
        assertFalse(service.validateMaterials(notification(effect, outboundMaterial, inboundMaterial)));
    }

    @ParameterizedTest
    @EnumSource(value = EffectEnumeration.class, names = {"DEMAND_REDUCTION", "DEMAND_INCREASE"})
    void validateMaterials_demandEffect_allowsOnlyMaterialsThePartnerSupplies(EffectEnumeration effect) {
        assertTrue(service.validateMaterials(notification(effect, inboundMaterial)));
        assertFalse(service.validateMaterials(notification(effect, outboundMaterial)));
        assertFalse(service.validateMaterials(notification(effect, inboundMaterial, outboundMaterial)));
    }

    @ParameterizedTest
    @EnumSource(EffectEnumeration.class)
    void validateMaterials_materialWithoutRelationToPartner_isRejected(EffectEnumeration effect) {
        assertFalse(service.validateMaterials(notification(effect, unrelatedMaterial)));
    }

    @Test
    void validateMaterials_noMaterials_isValid() {
        assertTrue(service.validateMaterials(notification(EffectEnumeration.CAPACITY_REDUCTION)));
    }

    @Test
    void validateMaterials_materialsWithoutEffect_isRejected() {
        assertFalse(service.validateMaterials(notification(null, outboundMaterial)));
    }

    private OwnDemandAndCapacityNotification notification(EffectEnumeration effect, Material... materials) {
        return OwnDemandAndCapacityNotification.builder()
            .partner(partner)
            .effect(effect)
            .materials(List.of(materials))
            .build();
    }
}
