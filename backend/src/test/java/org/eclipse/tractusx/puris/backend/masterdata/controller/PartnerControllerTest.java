/*
 * Copyright (c) 2023 Volkswagen AG
 * Copyright (c) 2023 Contributors to the Eclipse Foundation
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
package org.eclipse.tractusx.puris.backend.masterdata.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.eclipse.tractusx.puris.backend.common.TestConfig;
import org.eclipse.tractusx.puris.backend.common.security.DtrSecurityConfiguration;
import org.eclipse.tractusx.puris.backend.common.security.SecurityConfig;
import org.eclipse.tractusx.puris.backend.common.security.annotation.WithMockApiKey;
import org.eclipse.tractusx.puris.backend.common.security.logic.ApiKeyAuthenticationProvider;
import org.eclipse.tractusx.puris.backend.common.util.VariablesService;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Address;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.PolicyProfileVersionEnumeration;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Site;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.AddressDto;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.PartnerDto;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.SiteDto;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.PartnerService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(PartnerController.class)
@Import({SecurityConfig.class, ApiKeyAuthenticationProvider.class, DtrSecurityConfiguration.class, VariablesService.class, TestConfig.class})
public class PartnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PartnerService partnerService;

    @MockBean
    private MaterialPartnerRelationService mprService;

    private final ModelMapper modelMapper = new ModelMapper();
    private final String bpnl = "BPNL2222222222RR";
    private final String edcUrl = "https://example.com";
    private final String partnerBpnl = "BPNL3333333333RR";
    private final String bpna = "BPNA1234567890AA";
    private final String bpns = "BPNS1234567890SS";
    private final PartnerDto partnerDto = new PartnerDto(UUID.randomUUID(), "TestPartner", edcUrl, bpnl, null, null, PolicyProfileVersionEnumeration.POLICY_PROFILE_2509);
    private final Partner existingPartner = new Partner("TestPartner", edcUrl, bpnl, bpns, "TestSite", bpna, "Test Street", "Test City", "DE", PolicyProfileVersionEnumeration.POLICY_PROFILE_2509);

    @Test
    @WithMockApiKey
    void createPartnerTest() throws Exception {
        // given
        PartnerDto partnerDto = new PartnerDto();
        partnerDto.setBpnl(bpnl);
        partnerDto.setName("TestPartnerDto");
        partnerDto.setEdcUrl(edcUrl);

        // when
        Partner createdPartner = modelMapper.map(partnerDto, Partner.class);
        when(partnerService.findByBpnl(bpnl)).thenReturn(null);
        when(partnerService.create(createdPartner)).thenReturn(createdPartner);

        // then
        mockMvc.perform(post("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(partnerDto)))
            .andExpect(MockMvcResultMatchers.status().isOk());

        verify(partnerService).create(createdPartner);
    }

    @Test
    @WithMockApiKey
    void addAddressTest() throws Exception {
        // given
        AddressDto addressDto = new AddressDto();
        addressDto.setBpna(bpna);
        addressDto.setCountry("DE");
        addressDto.setStreetAndNumber("Test Street 2");
        addressDto.setZipCodeAndCity("Test City 2");

        // when
        when(partnerService.findByBpnl(partnerBpnl)).thenReturn(existingPartner);
        Address newAddress = modelMapper.map(addressDto, Address.class);
        when(partnerService.update(existingPartner)).thenReturn(existingPartner);

        // then
        mockMvc.perform(put("/partners/putAddress")
                .param("partnerBpnl", partnerBpnl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(addressDto)))
            .andExpect(MockMvcResultMatchers.status().isOk());

        verify(partnerService).update(existingPartner);
    }

    @Test
    @WithMockApiKey
    void addSiteTest() throws Exception {
        // given
        SiteDto siteDto = new SiteDto();
        siteDto.setName("TestSite");
        siteDto.setBpns(bpns);

        // when
        when(partnerService.findByBpnl(partnerBpnl)).thenReturn(existingPartner);
        Site newSite = modelMapper.map(siteDto, Site.class);
        when(partnerService.update(existingPartner)).thenReturn(existingPartner);

        // then
        mockMvc.perform(put("/partners/putSite")
                .param("partnerBpnl", partnerBpnl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(siteDto)))
            .andExpect(MockMvcResultMatchers.status().isOk());

        verify(partnerService).update(existingPartner);
    }

    @Test
    @WithMockApiKey
    void getPartnerTest() throws Exception {
        // when
        when(partnerService.findByBpnl(partnerBpnl)).thenReturn(existingPartner);
        PartnerDto partnerDto = modelMapper.map(existingPartner, PartnerDto.class);

        // then
        mockMvc.perform(get("/partners")
                .param("partnerBpnl", partnerBpnl))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.bpnl").value(bpnl));

        verify(partnerService).findByBpnl(partnerBpnl);
    }

    @Test
    @WithMockApiKey
    void listPartnersTest() throws Exception {
        // given
        Partner partner1 = new Partner();
        partner1.setBpnl(partnerBpnl);
        Partner partner2 = new Partner();
        partner2.setBpnl("BPNL4444444444RR");
        List<Partner> partnerList = Arrays.asList(partner1, partner2);

        // when
        PartnerDto dto1 = modelMapper.map(partner1, PartnerDto.class);
        PartnerDto dto2 = modelMapper.map(partner2, PartnerDto.class);
        List<PartnerDto> dtoList = Arrays.asList(dto1, dto2);
        when(partnerService.findAll()).thenReturn(partnerList);

        // then
        mockMvc.perform(get("/partners/all")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].bpnl").exists())
            .andExpect(MockMvcResultMatchers.jsonPath("$[1].bpnl").exists());

        verify(partnerService).findAll();
    }

    @Test
    @WithMockApiKey
    void getOwnSitesWithSitesTest() throws Exception {
        // given
        Partner ownPartnerEntity = new Partner();
        ownPartnerEntity.setBpnl(partnerBpnl);
        TreeSet<Site> treeSet = new TreeSet<>();
        Site site1 = new Site();
        site1.setBpns(bpns);
        site1.setName("testSite1");

        Site site2 = new Site();
        site2.setBpns("BPNS2234567890SS");
        site2.setName("testSite2");

        treeSet.add(site1);
        treeSet.add(site2);
        ownPartnerEntity.setSites(treeSet);

        // when
        when(partnerService.getOwnPartnerEntity()).thenReturn(ownPartnerEntity);
        SiteDto dto1 = modelMapper.map(site1, SiteDto.class);
        SiteDto dto2 = modelMapper.map(site2, SiteDto.class);

        // then
        mockMvc.perform(get("/partners/ownSites")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].bpns").exists())
            .andExpect(MockMvcResultMatchers.jsonPath("$[1].bpns").exists());

        verify(partnerService, times(2)).getOwnPartnerEntity();
    }

    @Test
    @WithMockApiKey
    void getOwnSitesWithoutSitesTest() throws Exception {
        // given
        Partner ownPartnerEntity = new Partner();
        ownPartnerEntity.setSites(null);

        // when
        when(partnerService.getOwnPartnerEntity()).thenReturn(ownPartnerEntity);

        // then
        mockMvc.perform(get("/partners/ownSites")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$").isEmpty());

        verify(partnerService).getOwnPartnerEntity();
    }

    @Test
    @WithMockApiKey
    void getMaterialsFilteredByDirectionTest() throws Exception {
        // given
        Partner otherPartner = new Partner("OtherPartner", edcUrl, partnerBpnl, bpna, "Other Street", "Other City", "DE", PolicyProfileVersionEnumeration.POLICY_PROFILE_2509);
        otherPartner.setUuid(UUID.randomUUID());
        existingPartner.setUuid(UUID.randomUUID());
        Material supplied = new Material(true, false, "MNR-SUPPLIED", "cx-supplied", "Supplied", new Date());
        Material bought = new Material(false, true, "MNR-BOUGHT", "cx-bought", "Bought", new Date());
        Material both = new Material(true, true, "MNR-BOTH", "cx-both", "Both", new Date());
        Material otherPartnersMaterial = new Material(false, true, "MNR-OTHER", "cx-other", "Other", new Date());

        // when
        when(partnerService.findByBpnl(bpnl)).thenReturn(existingPartner);
        when(mprService.findAll()).thenReturn(List.of(
            new MaterialPartnerRelation(supplied, existingPartner, "P-SUPPLIED", true, false),
            new MaterialPartnerRelation(bought, existingPartner, "P-BOUGHT", false, true),
            new MaterialPartnerRelation(both, existingPartner, "P-BOTH", true, true),
            new MaterialPartnerRelation(otherPartnersMaterial, otherPartner, "P-OTHER", false, true)
        ));

        // then
        mockMvc.perform(get("/partners/{partnerBpnl}/materials", bpnl))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[*].ownMaterialNumber").value(
                Matchers.containsInAnyOrder("MNR-SUPPLIED", "MNR-BOUGHT", "MNR-BOTH")));

        mockMvc.perform(get("/partners/{partnerBpnl}/materials", bpnl).param("direction", "INBOUND"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[*].ownMaterialNumber").value(
                Matchers.containsInAnyOrder("MNR-SUPPLIED", "MNR-BOTH")));

        mockMvc.perform(get("/partners/{partnerBpnl}/materials", bpnl).param("direction", "OUTBOUND"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$[*].ownMaterialNumber").value(
                Matchers.containsInAnyOrder("MNR-BOUGHT", "MNR-BOTH")));

        mockMvc.perform(get("/partners/{partnerBpnl}/materials", bpnl).param("direction", "SIDEWAYS"))
            .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    private static String asJsonString(Object obj) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
