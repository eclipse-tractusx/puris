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

package org.eclipse.tractusx.puris.backend.masterdata.logic.adapter;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Material;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.MaterialPartnerRelation;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Partner;
import org.eclipse.tractusx.puris.backend.masterdata.domain.model.Site;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.FunctionEnum;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v2.PartSitesInformationAsPlanned;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v1.PartTypeInformationLegacySAMM;
import org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v2.PartTypeInformationSAMM;
import org.eclipse.tractusx.puris.backend.masterdata.logic.service.MaterialPartnerRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PartTypeInformationSammMapper {

    @Autowired
    private MaterialPartnerRelationService mprService;

    /**
     * From a suppliers perspective, generate a PartTypeInformation 2.0.0 SAMM from a
     * product-material. This is the default version used internally.
     *
     * @param material  the material
     * @return          the SAMM generated from the given material
     */
    public PartTypeInformationSAMM productToSamm(Material material, Partner requestingPartner) {
        if (!material.isProductFlag()) {
            return null;
        }
        PartTypeInformationSAMM samm = new PartTypeInformationSAMM();
        samm.setGlobalAssetId(material.getMaterialNumberCx());
        samm.getPartTypeInformation().setManufacturerPartId(material.getOwnMaterialNumber());
        samm.getPartTypeInformation().setNameAtManufacturer(material.getName());
        samm.getPartTypeInformation().setNameAtManufacturer(material.getName());
        samm.setPartSitesInformationAsPlanned(ownSitesToPartSitesInformation(findRelation(material, requestingPartner)));
 
        return samm;
    }

    /**
     * From a suppliers perspective, generate a PartTypeInformation 1.0.0 SAMM from a
     * product-material. Only to be used when a partner explicitly requests the legacy version.
     *
     * @param material  the material
     * @return          the legacy SAMM generated from the given material
     */
    public PartTypeInformationLegacySAMM productToLegacySamm(Material material, Partner requestingPartner) {
        if (!material.isProductFlag()) {
            return null;
        }
        PartTypeInformationLegacySAMM samm = new PartTypeInformationLegacySAMM();
        samm.setCatenaXId(material.getMaterialNumberCx());
        samm.getPartTypeInformation().setManufacturerPartId(material.getOwnMaterialNumber());
        samm.getPartTypeInformation().setNameAtManufacturer(material.getName());
        samm.getPartTypeInformation().setNameAtManufacturer(material.getName());
        samm.setPartSitesInformationAsPlanned(ownSitesToPartSitesInformation(findRelation(material, requestingPartner)).stream()
            .map(PartTypeInformationSammMapper::toLegacy)
            .collect(Collectors.toCollection(HashSet::new)));
 
        return samm;
    }

    /**
     * Converts the own site designations of the given relation into partSitesInformationAsPlanned:
     * ownProducingSites is PRODUCTION and ownDemandingSites is WAREHOUSE.
     * SPARE_PART_WAREHOUSE is not used. 
     */
    public Set<PartSitesInformationAsPlanned> ownSitesToPartSitesInformation(MaterialPartnerRelation mpr) {
        Set<PartSitesInformationAsPlanned> result = new HashSet<>();
        if (mpr == null) {
            return result;
        }
        if (mpr.getOwnProducingSites() != null) {
            mpr.getOwnProducingSites().forEach(site ->
                result.add(new PartSitesInformationAsPlanned(site.getBpns(), FunctionEnum.PRODUCTION, null, null)));
        }
        if (mpr.getOwnDemandingSites() != null) {
            mpr.getOwnDemandingSites().forEach(site ->
                result.add(new PartSitesInformationAsPlanned(site.getBpns(), FunctionEnum.WAREHOUSE, null, null)));
        }
        return result;
    }

    /**
     * This method will accept a PartTypeInformation 2.0.0 SAMM from a specific supplier partner,
     * that is meant to update the information on a specific material.
     *
     * @param material          the material
     * @param samm              the SAMM
     * @param sendingPartner    the partner, you received the SAMM from
     */
    public void updateMaterialFromSamm(@NonNull Material material, @NonNull PartTypeInformationSAMM samm,
                                       @NonNull Partner sendingPartner) {
        try {
            Objects.requireNonNull(samm.getPartTypeInformation(), "Missing PartTypeInformation");
            updateMaterialPartnerRelation(material, sendingPartner,
                samm.getGlobalAssetId(),
                samm.getPartTypeInformation().getManufacturerPartId(),
                samm.getPartTypeInformation().getNameAtManufacturer(),
                samm.getPartSitesInformationAsPlanned());  
        } catch (Exception e) {
            log.error("Invalid PartTypeInformation 2.0.0 Samm from Partner " + sendingPartner.getBpnl() + "\n" + samm, e);
        }
    }

        /**
     * This method will accept a PartTypeInformation 1.0.0 SAMM from a specific supplier partner,
     * that is meant to update the information on a specific material.
     *
     * @param material          the material
     * @param samm              the legacy SAMM
     * @param sendingPartner    the partner, you received the SAMM from
     */
    public void updateMaterialFromLegacySamm(@NonNull Material material, @NonNull PartTypeInformationLegacySAMM samm,
                                             @NonNull Partner sendingPartner) {
        try {
            Objects.requireNonNull(samm.getPartTypeInformation(), "Missing PartTypeInformation");
            updateMaterialPartnerRelation(material, sendingPartner,
                samm.getCatenaXId(),
                samm.getPartTypeInformation().getManufacturerPartId(),
                samm.getPartTypeInformation().getNameAtManufacturer(),
                fromLegacy(samm.getPartSitesInformationAsPlanned()));
        } catch (Exception e) {
            log.error("Invalid PartTypeInformation 1.0.0 Samm from Partner " + sendingPartner.getBpnl() + "\n" + samm, e);
        }
    }

    /**
     * Applies the version independent content of a PartTypeInformation SAMM to the
     * MaterialPartnerRelation of the given material and partner.
     *
     * @param material              the material
     * @param sendingPartner        the partner, you received the SAMM from
     * @param cxId                  the globalAssetId (2.0.0) or catenaXId (1.0.0)
     * @param partId                the manufacturerPartId
     * @param nameAtManufacturer    the nameAtManufacturer
     * @param partSites             the part sites information
     */
    private void updateMaterialPartnerRelation(Material material, Partner sendingPartner, String cxId, String partId, String nameAtManufacturer, Collection<PartSitesInformationAsPlanned> partSites) {
        var mpr = mprService.find(material, sendingPartner);
        Objects.requireNonNull(mpr, "Missing Material Partner Relation");
        Objects.requireNonNull(partId, "Missing PartId");
        Objects.requireNonNull(nameAtManufacturer, "Missing nameAtManufacturer");
        Objects.requireNonNull(cxId, "Missing CatenaXId from partner");
 
        // Receive update for Partner Material Number.
        if (!partId.equals(mpr.getPartnerMaterialNumber())) {
            // Notification if partner changed the Material Number for his product
            if (mpr.getPartnerMaterialNumber() != null) {
                // This should never happen, because partners are not expected to change the materialNumber
                // of an existing material
                log.warn("Replacing previous Partner-MaterialNumber " + mpr.getPartnerMaterialNumber() + " with new PartId from SAMM: " + partId + " by Partner " + sendingPartner.getBpnl());
            }
            mpr.setPartnerMaterialNumber(partId);
        }
 
        // Receive update for Partner's Name for Material
        if (!nameAtManufacturer.equals(mpr.getNameAtManufacturer())) {
            // Notification if partner changed the Name for his product
            if (mpr.getNameAtManufacturer() != null) {
                log.warn("Replacing previous Name at Manufacturer " + mpr.getNameAtManufacturer() + " with new Name from SAMM: " + nameAtManufacturer + " by Partner " + sendingPartner.getBpnl());
            }
            mpr.setNameAtManufacturer(nameAtManufacturer);
        }
 
        if (!cxId.equals(mpr.getPartnerCXNumber())) {
            if (mpr.getPartnerCXNumber() != null) {
                log.warn("Replacing previous Partner CX Number " + mpr.getPartnerCXNumber() + " with new Partner CX Number from SAMM: " + cxId + " by Partner " + sendingPartner.getBpnl());
            }
            mpr.setPartnerCXNumber(cxId);
        }
        updatePartnerSiteDesignations(mpr, partSites);
        mprService.update(mpr);
    }

    /**
     * Sets the partner site designations of the given relation based on the received partSitesInformationAsPlanned:
     * PRODUCTION is partnerProducingSites and WAREHOUSE is partnerDemandingSites.
     * SPARE_PART_WAREHOUSE is ignored. 
     */
    public void updatePartnerSiteDesignations(@NonNull MaterialPartnerRelation mpr, Collection<PartSitesInformationAsPlanned> partSites) {
        Partner partner = mpr.getPartner();
        Map<String, Site> knownPartnerSites = partner.getSites() == null ? Map.of() : partner.getSites().stream().collect(Collectors.toMap(Site::getBpns, Function.identity(), (a, b) -> a));
        SortedSet<Site> producingSites = new TreeSet<>();
        SortedSet<Site> demandingSites = new TreeSet<>();
        for (var partSite : partSites == null ? Set.<PartSitesInformationAsPlanned>of() : partSites) {
            if (partSite == null || partSite.getSiteId() == null || partSite.getFunction() == null || partSite.getFunction() == FunctionEnum.SPARE_PART_WAREHOUSE) {
                continue;
            }
            Site site = knownPartnerSites.get(partSite.getSiteId());
            if (site == null) {
                log.warn("Ignoring site {} with function '{}' received from partner {} for material {}: site is not known for this partner.", partSite.getSiteId().replaceAll("[\\r\\n]", "_"), partSite.getFunction().getValue(), partner.getBpnl(), mpr.getMaterial().getOwnMaterialNumber());
                continue;
            }
            switch (partSite.getFunction()) {
                case PRODUCTION -> producingSites.add(site);
                case WAREHOUSE -> demandingSites.add(site);
                default -> { }
            }
        }
        log.info("Site designations of partner {} for material {}: producing {}, demanding {}", partner.getBpnl(), mpr.getMaterial().getOwnMaterialNumber(), producingSites.stream().map(Site::getBpns).toList(), demandingSites.stream().map(Site::getBpns).toList());
        mpr.setPartnerProducingSites(producingSites);
        mpr.setPartnerDemandingSites(demandingSites);
    }

    /**
     * Converts partSitesInformationAsPlanned of a PartTypeInformation 1.0.0 SAMM into the 2.0.0 representation.
     */
    public static Set<PartSitesInformationAsPlanned> fromLegacy(Collection<org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v1.PartSitesInformationAsPlanned> legacyPartSites) {
        if (legacyPartSites == null) {
            return new HashSet<>();
        }
        return legacyPartSites.stream()
            .filter(Objects::nonNull)
            .map(legacy -> new PartSitesInformationAsPlanned(legacy.getCatenaXsiteId(), legacy.getFunction(), legacy.getFunctionValidFrom(), legacy.getFunctionValidUntil()))
            .collect(Collectors.toCollection(HashSet::new));
    }

    private static org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v1.PartSitesInformationAsPlanned toLegacy( PartSitesInformationAsPlanned partSite) {
        return new org.eclipse.tractusx.puris.backend.masterdata.logic.dto.parttypeinformation.v1.PartSitesInformationAsPlanned(partSite.getSiteId(), partSite.getFunction(), partSite.getFunctionValidFrom(), partSite.getFunctionValidUntil());
    }

    private MaterialPartnerRelation findRelation(Material material, Partner partner) {
        if (partner == null) {
            return null;
        }
        return mprService.find(material, partner);
    }
}
