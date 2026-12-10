/*
 * Copyright (c) 2023 Volkswagen AG
 * Copyright (c) 2023 Fraunhofer-Gesellschaft zur Foerderung der angewandten Forschung e.V.
 * (represented by Fraunhofer ISST)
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
package org.eclipse.tractusx.puris.backend.masterdata.domain.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.eclipse.tractusx.puris.backend.common.util.PatternStore;

import java.io.Serializable;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.UUID;

/**
 * <p>This class represents a relation between an instance of the {@link Material} Entity
 * and one instance of the {@link Partner} Entity. For each pair of Material and Partner
 * Entities there exists at most one MaterialPartnerRelation. </p>
 * <p>This class stores, under which identifier (material number) the Partner knows
 * this Material, and whether this Partner is a supplier or a customer of the Material.</p>
 *
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
public class MaterialPartnerRelation {

    @EmbeddedId
    private Key key;

    /**
     * The global Catena-X identifier, set based on the respective role.
     * In case the supplier generated the MPR, it is usually left empty.
     * In case it was a customer, the material uses the CX-ID provided by the supplier.
     */
    @Pattern(regexp = PatternStore.URN_OR_UUID_STRING)
    private String partnerCXNumber;
    @Pattern(regexp = PatternStore.NON_EMPTY_NON_VERTICAL_WHITESPACE_STRING)
    private String partnerMaterialNumber;
    @Pattern(regexp = PatternStore.NON_EMPTY_NON_VERTICAL_WHITESPACE_STRING)
    private String nameAtManufacturer;
    private boolean partnerSuppliesMaterial;
    private boolean partnerBuysMaterial;

    @ManyToOne
    private Material material;

    @ManyToOne
    private Partner partner;
    @OneToMany(cascade = CascadeType.ALL)
    @Valid
    /**
     * Contains all own Sites (BPNSs) that produce the specified Material for the partner.
     */
    private SortedSet<Site> ownProducingSites;
    @OneToMany(cascade = CascadeType.ALL)
    @Valid
    /**
     * Contains all own Sites (BPNSs) that stock the specified Material from the partner.
     */
    private SortedSet<Site> ownDemandingSites;

    /**
     * Contains all Sites (BPNSs) of the partner that produce the specified Material.
     */
    @OneToMany
    private SortedSet<Site> partnerProducingSites = new TreeSet<>();
    /**
     * Contains all Sites (BPNSs) of the partner that stock / demand the specified Material.
     */
    @OneToMany
    private SortedSet<Site> partnerDemandingSites = new TreeSet<>();

    public MaterialPartnerRelation() {
        this.key = new Key();
    }

   public MaterialPartnerRelation(Material material, Partner partner, String partnerMaterialNumber,
            boolean partnerSupplies, boolean partnerBuys, SortedSet<Site> ownProducingSites, SortedSet<Site> ownDemandingSites) {
        this.material = material;
        this.partner = partner;
        this.key = new Key(material.getOwnMaterialNumber(), partner.getUuid());
        this.partnerMaterialNumber = partnerMaterialNumber;
        this.partnerSuppliesMaterial = partnerSupplies;
        this.partnerBuysMaterial = partnerBuys;
        this.ownProducingSites = ownProducingSites;
        this.ownDemandingSites = ownDemandingSites;
    }

    @Override
    public String toString() {
        return "MaterialPartnerRelation{" +
            "key=" + key +
            ", partnerMaterialNumber='" + partnerMaterialNumber + '\'' +
            ", partnerSuppliesMaterial=" + partnerSuppliesMaterial +
            ", partnerBuysMaterial=" + partnerBuysMaterial +
            ", material=" + material.getOwnMaterialNumber() +
            ", nameAtManufacturer=" + this.getNameAtManufacturer() +
            ", partner=" + partner.getBpnl() +
            ", ownProducingSites=" + (ownProducingSites != null ? ownProducingSites.toString() : "null") +
            ", ownDemandingSites=" + (ownDemandingSites != null ? ownDemandingSites.toString() : "null") +
            ", partnerProducingSites=" + (partnerProducingSites != null ? partnerProducingSites.toString() : "null") +
            ", partnerDemandingSites=" + (partnerDemandingSites != null ? partnerDemandingSites.toString() : "null") +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MaterialPartnerRelation that)) return false;
        return Objects.equals(key, that.key);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }

    @Embeddable
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class Key implements Serializable {

        @Column(name = "key_ownMaterialNumber")
        @Pattern(regexp = PatternStore.NON_EMPTY_NON_VERTICAL_WHITESPACE_STRING)
        private String ownMaterialNumber;

        @Column(name = "key_uuid")
        private UUID partnerUuid;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key)) return false;
            Key key = (Key) o;
            return Objects.equals(ownMaterialNumber, key.ownMaterialNumber) && Objects.equals(partnerUuid, key.partnerUuid);
        }

        @Override
        public int hashCode() {
            return Objects.hash(ownMaterialNumber, partnerUuid);
        }
    }
}
